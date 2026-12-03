package com.company.compliance;

import com.company.compliance.exception.InputValidationException;
import com.company.compliance.formatter.ConsoleReportFormatter;
import com.company.compliance.reader.RuleCsvReader;
import com.company.compliance.reader.TransactionJsonReader;
import com.company.compliance.service.ComplianceEvaluator;
import com.company.compliance.service.RuleEvaluator;
import com.company.compliance.service.TransactionFieldResolver;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;

public final class TransactionComplianceApplication {

    private static final Path TRANSACTIONS_FILE =
        Path.of("data", "transactions.json");

    private static final Path RULES_FILE =
        Path.of("data", "rules.csv");

    private TransactionComplianceApplication() {
    }

    public static void main(final String[] args) {

        try {
            ObjectMapper objectMapper = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

            TransactionJsonReader transactionReader = new TransactionJsonReader(objectMapper);
            RuleCsvReader ruleReader = new RuleCsvReader();

            var transactions = transactionReader.read(TRANSACTIONS_FILE);
            var rules = ruleReader.read(RULES_FILE);

            TransactionFieldResolver fieldResolver = new TransactionFieldResolver();
            RuleEvaluator ruleEvaluator = new RuleEvaluator(fieldResolver);
            ComplianceEvaluator complianceEvaluator = new ComplianceEvaluator(ruleEvaluator);

            var evaluations = complianceEvaluator.evaluate(transactions, rules);

            ConsoleReportFormatter formatter = new ConsoleReportFormatter();

            System.out.println(formatter.format(evaluations));


        } catch (IOException | InputValidationException exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        }

    }


}
