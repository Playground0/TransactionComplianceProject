package com.company.compliance.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RuleFieldTest {

    @Test
    void shouldResolveCsvFieldName() {
        assertEquals(RuleField.TIMESTAMP_HOUR, RuleField.fromCsvName("timestamp.hour"));
        assertEquals(RuleField.TRANSACTION_TYPE, RuleField.fromCsvName("transaction_type"));
    }

    @Test
    void shouldRejectUnknownCsvFieldName() {
        assertThrows(IllegalArgumentException.class, () -> RuleField.fromCsvName("unknown_field"));
    }
}
