package com.company.compliance.models;

import java.util.Arrays;

/** Supported transaction fields that can be referenced by a rule. */
public enum RuleField {
    TRANSACTION_ID("transaction_id", ValueType.STRING),
    TIMESTAMP("timestamp", ValueType.STRING),
    TIMESTAMP_HOUR("timestamp.hour", ValueType.NUMBER),
    AMOUNT("amount", ValueType.NUMBER),
    CURRENCY("currency", ValueType.STRING),
    COUNTRY("country", ValueType.STRING),
    CUSTOMER_ID("customer_id", ValueType.STRING),
    ACCOUNT_TYPE("account_type", ValueType.STRING),
    TRANSACTION_TYPE("transaction_type", ValueType.STRING);

    private final String csvName;
    private final ValueType valueType;

    RuleField(String csvName, ValueType valueType) {
        this.csvName = csvName;
        this.valueType = valueType;
    }

    public String csvName() {
        return csvName;
    }

    public ValueType valueType() {
        return valueType;
    }

    public static RuleField fromCsvName(String csvName) {
        return Arrays.stream(values())
                .filter(field -> field.csvName.equals(csvName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported rule field: " + csvName));
    }

    public enum ValueType {
        STRING,
        NUMBER
    }
}
