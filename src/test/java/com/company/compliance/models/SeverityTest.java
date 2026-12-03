package com.company.compliance.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SeverityTest {

    @Test
    void shouldResolveSupportedSeverity() {
        assertEquals(Severity.CRITICAL, Severity.fromValue("CRITICAL"));
    }

    @Test
    void shouldRejectUnknownSeverity() {
        assertThrows(IllegalArgumentException.class, () -> Severity.fromValue("URGENT"));
    }
}
