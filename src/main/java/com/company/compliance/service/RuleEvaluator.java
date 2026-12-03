package com.company.compliance.service;

import com.company.compliance.models.Rule;
import com.company.compliance.models.Transaction;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Objects;


public final class RuleEvaluator {

    private final TransactionFieldResolver fieldResolver;

    public RuleEvaluator(TransactionFieldResolver fieldResolver) {
        this.fieldResolver = Objects.requireNonNull(fieldResolver, "fieldResolver cannot be null");
    }

    public boolean evaluate(Rule rule, Transaction transaction) {

        Objects.requireNonNull(rule, "rule cannot be null");
        Objects.requireNonNull(transaction, "transaction cannot be null");

        Object actualValue = Objects.requireNonNull(fieldResolver.resolve(transaction, rule.field()), "Resolved transaction field must not be null");

        String expectedValue = rule.value();

        return switch (rule.operator()) {
            case GREATER_THAN -> compareNumeric(actualValue, expectedValue) > 0;
            case LESS_THAN -> compareNumeric(actualValue, expectedValue) < 0;
            case EQUAL -> String.valueOf(actualValue).equals(expectedValue);
            case NOT_EQUAL -> !String.valueOf(actualValue).equals(expectedValue);
            case IN -> isValueInList(actualValue, expectedValue);
        };

    }

    private int compareNumeric(Object actualValue, String expectedValue) {

        if (!(actualValue instanceof Number)) {
            throw new IllegalArgumentException("Numeric comparison requires a numeric transaction field");
        }

        BigDecimal actual = new BigDecimal(actualValue.toString());
        BigDecimal expected = new BigDecimal(expectedValue);

        return actual.compareTo(expected);
    }

    private boolean isValueInList(Object actualValue, String expectedValue) {
        String actual = String.valueOf(actualValue);
        return Arrays.stream(expectedValue.split(",")).map(String::trim).anyMatch(actual::equals);
    }

}
