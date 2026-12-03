package com.company.compliance.service;

import com.company.compliance.models.Rule;
import com.company.compliance.models.RuleField;
import com.company.compliance.models.RuleOperator;
import com.company.compliance.models.Severity;
import com.company.compliance.models.Transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class RuleEvaluatorTest {

    private RuleEvaluator ruleEvaluator;

    @BeforeEach
    void setUp() {
        TransactionFieldResolver fieldResolver =
            new TransactionFieldResolver();

        ruleEvaluator = new RuleEvaluator(fieldResolver);
    }

    // --------------------------------------------------
    // Numeric operator tests
    // --------------------------------------------------

    @ParameterizedTest
    @CsvSource({
        "15000, 10000, GREATER_THAN, true",
        "10000, 10000, GREATER_THAN, false",
        "50000, 40000, GREATER_THAN, true",
        "500, 1000, LESS_THAN, true",
        "1000, 1000, LESS_THAN, false",
        "1500, 1000, LESS_THAN, false"
    })
    void shouldEvaluateNumericOperators(
        String actual,
        String expected,
        RuleOperator operator,
        boolean expectedResult
    ) {
        Transaction transaction = createTransaction(
            new BigDecimal(actual),
            "US",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.AMOUNT,
            operator,
            expected
        );

        boolean result = ruleEvaluator.evaluate(rule, transaction);

        assertEquals(expectedResult, result);
    }

    // --------------------------------------------------
    // String equality tests
    // --------------------------------------------------

    @ParameterizedTest
    @CsvSource({
        "BUSINESS, BUSINESS, EQUAL, true",
        "BUSINESS, PERSONAL, EQUAL, false",
        "BUSINESS, business, EQUAL, false",
        "BUSINESS, PERSONAL, NOT_EQUAL, true",
        "BUSINESS, BUSINESS, NOT_EQUAL, false",
        "BUSINESS, business, NOT_EQUAL, true"
    })
    void shouldEvaluateStringOperators(
        String actual,
        String expected,
        RuleOperator operator,
        boolean expectedResult
    ) {
        Transaction transaction = createTransaction(
            new BigDecimal("15000"),
            "US",
            Instant.parse("2024-01-15T10:00:00Z"),
            actual
        );

        Rule rule = createRule(
            RuleField.ACCOUNT_TYPE,
            operator,
            expected
        );

        boolean result = ruleEvaluator.evaluate(rule, transaction);

        assertEquals(expectedResult, result);
    }

    // --------------------------------------------------
    // IN operator tests
    // --------------------------------------------------

    @Test
    void shouldReturnTrueWhenValueExistsInList() {

        Transaction transaction = createTransaction(
            new BigDecimal("500"),
            "IR",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.COUNTRY,
            RuleOperator.IN,
            "IR,KP,SY"
        );

        assertTrue(ruleEvaluator.evaluate(rule, transaction));
    }

    @Test
    void shouldReturnFalseWhenValueDoesNotExistInList() {

        Transaction transaction = createTransaction(
            new BigDecimal("500"),
            "GB",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.COUNTRY,
            RuleOperator.IN,
            "IR,KP,SY"
        );

        assertFalse(ruleEvaluator.evaluate(rule, transaction));
    }

    @Test
    void shouldHandleWhitespaceInListValues() {

        Transaction transaction = createTransaction(
            new BigDecimal("500"),
            "KP",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.COUNTRY,
            RuleOperator.IN,
            "IR, KP, SY"
        );

        assertTrue(ruleEvaluator.evaluate(rule, transaction));
    }

    @Test
    void shouldPerformCaseSensitiveListComparison() {

        Transaction transaction = createTransaction(
            new BigDecimal("500"),
            "IR",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.COUNTRY,
            RuleOperator.IN,
            "ir,kp,sy"
        );

        assertFalse(ruleEvaluator.evaluate(rule, transaction));
    }

    // --------------------------------------------------
    // Timestamp operator tests
    // --------------------------------------------------

    @ParameterizedTest
    @CsvSource({
        "2024-01-15T23:30:00Z, 22, true",
        "2024-01-15T22:30:00Z, 22, false",
        "2024-01-15T21:30:00Z, 22, false"
    })
    void shouldEvaluateTimestampHourInUtc(
        String timestamp,
        String expectedHour,
        boolean expectedResult
    ) {
        Transaction transaction = createTransaction(
            new BigDecimal("500"),
            "US",
            Instant.parse(timestamp),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.TIMESTAMP_HOUR,
            RuleOperator.GREATER_THAN,
            expectedHour
        );

        assertEquals(
            expectedResult,
            ruleEvaluator.evaluate(rule, transaction)
        );
    }

    // --------------------------------------------------
    // Invalid input tests
    // --------------------------------------------------

    @Test
    void shouldThrowExceptionWhenRuleIsNull() {

        Transaction transaction = createTransaction(
            new BigDecimal("500"),
            "US",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        assertThrows(
            NullPointerException.class,
            () -> ruleEvaluator.evaluate(null, transaction)
        );
    }

    @Test
    void shouldThrowExceptionWhenTransactionIsNull() {

        Rule rule = createRule(
            RuleField.AMOUNT,
            RuleOperator.GREATER_THAN,
            "10000"
        );

        assertThrows(
            NullPointerException.class,
            () -> ruleEvaluator.evaluate(rule, null)
        );
    }

    @Test
    void shouldThrowExceptionWhenNumericOperatorIsUsedWithStringField() {

        Transaction transaction = createTransaction(
            new BigDecimal("500"),
            "US",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.ACCOUNT_TYPE,
            RuleOperator.GREATER_THAN,
            "100"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleEvaluator.evaluate(rule, transaction)
        );
    }

    @Test
    void shouldThrowExceptionWhenNumericThresholdIsInvalid() {

        Transaction transaction = createTransaction(
            new BigDecimal("15000"),
            "US",
            Instant.parse("2024-01-15T10:00:00Z"),
            "PERSONAL"
        );

        Rule rule = createRule(
            RuleField.AMOUNT,
            RuleOperator.GREATER_THAN,
            "INVALID"
        );

        assertThrows(
            NumberFormatException.class,
            () -> ruleEvaluator.evaluate(rule, transaction)
        );
    }

    // --------------------------------------------------
    // Test data factories
    // --------------------------------------------------

    private Transaction createTransaction(
        BigDecimal amount,
        String country,
        Instant timestamp,
        String accountType
    ) {
        return new Transaction(
            "TXN001",
            timestamp,
            amount,
            "USD",
            country,
            "CUST001",
            accountType,
            "WIRE_TRANSFER"
        );
    }

    private Rule createRule(
        RuleField field,
        RuleOperator operator,
        String value
    ) {
        return new Rule(
            "R001",
            "test_rule",
            field,
            operator,
            value,
            Severity.HIGH
        );
    }
}
