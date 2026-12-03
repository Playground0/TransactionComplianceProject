package com.company.compliance.models;

import java.util.Objects;

/** Immutable compliance rule loaded from the rules CSV file. */
public record Rule(
        String ruleId,
        String ruleName,
        RuleField field,
        RuleOperator operator,
        String value,
        Severity severity
) {
    public Rule {
        ruleId = requireNonBlank(ruleId, "ruleId");
        ruleName = requireNonBlank(ruleName, "ruleName");
        Objects.requireNonNull(field, "field must not be null");
        Objects.requireNonNull(operator, "operator must not be null");
        value = requireNonBlank(value, "value");
        Objects.requireNonNull(severity, "severity must not be null");
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
