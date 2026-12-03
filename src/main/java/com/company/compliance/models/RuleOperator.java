package com.company.compliance.models;

import java.util.Arrays;

/** Operators supported by the transaction compliance rule format. */
public enum RuleOperator {
    GREATER_THAN("gt"),
    LESS_THAN("lt"),
    EQUAL("eq"),
    NOT_EQUAL("neq"),
    IN("in");

    private final String csvToken;

    RuleOperator(String csvToken) {
        this.csvToken = csvToken;
    }

    public String csvToken() {
        return csvToken;
    }

    public static RuleOperator fromCsvToken(String csvToken) {
        return Arrays.stream(values())
                .filter(operator -> operator.csvToken.equals(csvToken))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported rule operator: " + csvToken));
    }
}
