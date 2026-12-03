package com.company.compliance.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RuleOperatorTest {

    @Test
    void shouldResolveSupportedCsvTokens() {
        assertEquals(RuleOperator.GREATER_THAN, RuleOperator.fromCsvToken("gt"));
        assertEquals(RuleOperator.LESS_THAN, RuleOperator.fromCsvToken("lt"));
        assertEquals(RuleOperator.EQUAL, RuleOperator.fromCsvToken("eq"));
        assertEquals(RuleOperator.NOT_EQUAL, RuleOperator.fromCsvToken("neq"));
        assertEquals(RuleOperator.IN, RuleOperator.fromCsvToken("in"));
    }

    @Test
    void shouldRejectUnknownCsvToken() {
        assertThrows(IllegalArgumentException.class, () -> RuleOperator.fromCsvToken("contains"));
    }
}
