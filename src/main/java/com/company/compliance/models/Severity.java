package com.company.compliance.models;

import java.util.Arrays;

/** Severity assigned to a compliance rule. */
public enum Severity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    public static Severity fromValue(String value) {
        return Arrays.stream(values())
                .filter(severity -> severity.name().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported rule severity: " + value));
    }
}
