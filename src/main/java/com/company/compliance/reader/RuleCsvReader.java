package com.company.compliance.reader;

import com.company.compliance.models.Rule;
import com.company.compliance.models.RuleField;
import com.company.compliance.models.RuleOperator;
import com.company.compliance.models.Severity;
import com.company.compliance.exception.InputValidationException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public final class RuleCsvReader {

    private static final List<String> REQUIRED_HEADERS = List.of(
        "rule_id",
        "rule_name",
        "field",
        "operator",
        "value",
        "severity"
    );

    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder().setTrim(true).get();

    public List<Rule> read(Path filePath) throws IOException {

        Objects.requireNonNull(filePath, "filePath must not be null");

        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8);
             CSVParser parser = CSV_FORMAT.parse(reader)) {
            var records = parser.iterator();
            if (!records.hasNext()) {
                throw new InputValidationException("CSV file is empty or missing its header");
            }

            CSVRecord headerRecord = records.next();

            Map<String, Integer> headerIndexes = validateHeaders(headerRecord);

            List<Rule> rules = new ArrayList<>();
            Set<String> ruleIds = new HashSet<>();

            int position = 0;

            while (records.hasNext()) {

                CSVRecord record = records.next();
                position++;

                if (record.size() != headerRecord.size()) {
                    throw new InputValidationException("Rule at position " + position + " has an inconsistent number of columns");
                }

                Rule rule = parseRule(record, headerIndexes, position);

                if (!ruleIds.add(rule.ruleId())) {
                    throw new InputValidationException("Duplicate rule id " + rule.ruleId());
                }

                rules.add(rule);

            }
            return List.copyOf(rules);
        }

    }

    private Map<String, Integer> validateHeaders(CSVRecord headerRecord) {
        Map<String, Integer> headerIndexes = new HashMap<>();
        for (int index = 0; index < headerRecord.size(); index++) {
            String header = headerRecord.get(index).trim();

            if (header.isBlank()) {
                throw new InputValidationException("CSV header must not be blank");
            }

            if (headerIndexes.putIfAbsent(header, index) != null) {
                throw new InputValidationException("Duplicate CSV header: " + header);
            }

        }

        List<String> missingHeaders = REQUIRED_HEADERS.stream().filter(header -> !headerIndexes.containsKey(header)).toList();

        if (!missingHeaders.isEmpty()) {
            throw new InputValidationException("Missing required CSV header: " + missingHeaders);
        }

        return headerIndexes;


    }

    private Rule parseRule(CSVRecord record,
                           Map<String, Integer> headerIndexes,
                           int position) {
        String ruleId = requiredValue(
            record, headerIndexes, "rule_id", position
        );

        String ruleName = requiredValue(
            record, headerIndexes, "rule_name", position
        );

        String fieldValue = requiredValue(
            record, headerIndexes, "field", position
        );

        String operatorValue = requiredValue(
            record, headerIndexes, "operator", position
        );

        String value = requiredValue(
            record, headerIndexes, "value", position
        );

        String severityValue = requiredValue(
            record, headerIndexes, "severity", position
        );

        RuleField field = parseField(fieldValue, position);

        RuleOperator operator = parseOperator(
            operatorValue, position
        );

        Severity severity = parseSeverity(
            severityValue, position
        );

        validateRuleValue(field, operator, value, position);

        return new Rule(
            ruleId,
            ruleName,
            field,
            operator,
            value,
            severity
        );
    }

    private String requiredValue(
        CSVRecord record,
        Map<String, Integer> headerIndexes,
        String field,
        int position
    ) {

        String value = record.get(headerIndexes.get(field)).trim();

        if (value.isBlank()) {
            throw new InputValidationException(
                "Rule at position " + position
                    + ": field '" + field
                    + "' must not be blank"
            );
        }

        return value;
    }

    private RuleField parseField(String value, int position) {

        return switch (value) {
            case "amount" -> RuleField.AMOUNT;
            case "currency" -> RuleField.CURRENCY;
            case "country" -> RuleField.COUNTRY;
            case "customer_id" -> RuleField.CUSTOMER_ID;
            case "account_type" -> RuleField.ACCOUNT_TYPE;
            case "transaction_type" -> RuleField.TRANSACTION_TYPE;
            case "transaction_id" -> RuleField.TRANSACTION_ID;
            case "timestamp" -> RuleField.TIMESTAMP;
            case "timestamp.hour" -> RuleField.TIMESTAMP_HOUR;

            default -> throw new InputValidationException(
                "Rule at position " + position
                    + ": unsupported field '" + value + "'"
            );
        };
    }

    private RuleOperator parseOperator(String value, int position) {

        return switch (value) {
            case "gt" -> RuleOperator.GREATER_THAN;
            case "lt" -> RuleOperator.LESS_THAN;
            case "eq" -> RuleOperator.EQUAL;
            case "neq" -> RuleOperator.NOT_EQUAL;
            case "in" -> RuleOperator.IN;

            default -> throw new InputValidationException(
                "Rule at position " + position
                    + ": unsupported operator '" + value + "'"
            );
        };
    }

    private Severity parseSeverity(String value, int position) {

        try {
            return Severity.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new InputValidationException(
                "Rule at position " + position
                    + ": unsupported severity '" + value + "'",
                exception
            );
        }
    }

    private void validateRuleValue(
        RuleField field,
        RuleOperator operator,
        String value,
        int position
    ) {

        if (operator == RuleOperator.GREATER_THAN
            || operator == RuleOperator.LESS_THAN) {

            if (field != RuleField.AMOUNT
                && field != RuleField.TIMESTAMP_HOUR) {

                throw new InputValidationException(
                    "Rule at position " + position
                        + ": numeric operators require a numeric field"
                );
            }

            try {
                new BigDecimal(value);
            } catch (NumberFormatException exception) {
                throw new InputValidationException(
                    "Rule at position " + position
                        + ": invalid numeric threshold '" + value + "'",
                    exception
                );
            }
        }

        if (operator == RuleOperator.IN) {

            boolean containsBlankValue = Stream.of(value.split(",", -1))
                .map(String::trim)
                .anyMatch(String::isBlank);

            if (containsBlankValue) {
                throw new InputValidationException(
                    "Rule at position " + position
                        + ": IN operator contains a blank list value"
                );
            }
        }
    }

}
