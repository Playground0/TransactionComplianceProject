
package com.company.compliance.service;

import com.company.compliance.models.Breach;
import com.company.compliance.models.Rule;
import com.company.compliance.models.RuleField;
import com.company.compliance.models.RuleOperator;
import com.company.compliance.models.Severity;
import com.company.compliance.models.Transaction;
import com.company.compliance.models.TransactionEvaluation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComplianceEvaluatorTest {

    private ComplianceEvaluator complianceEvaluator;

    @BeforeEach
    void setUp() {
        TransactionFieldResolver fieldResolver =
            new TransactionFieldResolver();

        RuleEvaluator ruleEvaluator =
            new RuleEvaluator(fieldResolver);

        complianceEvaluator =
            new ComplianceEvaluator(ruleEvaluator);
    }

    // --------------------------------------------------
    // Multiple transactions and rules
    // --------------------------------------------------

    @Test
    void shouldEvaluateAllTransactionsAgainstAllRules() {

        List<Transaction> transactions = List.of(
            createTransaction("TXN001", "15000"),
            createTransaction("TXN002", "750"),
            createTransaction("TXN003", "100")
        );

        List<Rule> rules = List.of(
            createRule("R001", "500", Severity.HIGH),
            createRule("R002", "10000", Severity.CRITICAL),
            createRule("R003", "1000", Severity.MEDIUM)
        );

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(transactions, rules);

        assertEquals(3, results.size());

        assertEquals(
            List.of("R001", "R002", "R003"),
            getBreachedRuleIds(results.get(0))
        );

        assertEquals(
            List.of("R001"),
            getBreachedRuleIds(results.get(1))
        );

        assertTrue(results.get(2).breaches().isEmpty());
    }

    // --------------------------------------------------
    // Rule sorting
    // --------------------------------------------------

    @Test
    void shouldSortBreachesByRuleIdRegardlessOfInputRuleOrder() {

        Transaction transaction = createTransaction(
            "TXN001",
            "15000"
        );

        List<Rule> rules = List.of(
            createRule("R003", "1000", Severity.MEDIUM),
            createRule("R001", "500", Severity.HIGH),
            createRule("R002", "10000", Severity.CRITICAL)
        );

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(
                List.of(transaction),
                rules
            );

        assertEquals(
            List.of("R001", "R002", "R003"),
            getBreachedRuleIds(results.get(0))
        );
    }

    // --------------------------------------------------
    // Transaction ordering
    // --------------------------------------------------

    @Test
    void shouldPreserveOriginalTransactionOrder() {

        List<Transaction> transactions = List.of(
            createTransaction("TXN003", "300"),
            createTransaction("TXN001", "15000"),
            createTransaction("TXN002", "750")
        );

        List<Rule> rules = List.of(
            createRule("R001", "500", Severity.HIGH)
        );

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(transactions, rules);

        assertEquals(
            List.of("TXN003", "TXN001", "TXN002"),
            results.stream()
                .map(result -> result.transaction().transactionId())
                .toList()
        );
    }

    // --------------------------------------------------
    // No breach scenarios
    // --------------------------------------------------

    @Test
    void shouldReturnEmptyBreachListWhenNoRulesMatch() {

        List<Transaction> transactions = List.of(
            createTransaction("TXN001", "100"),
            createTransaction("TXN002", "200")
        );

        List<Rule> rules = List.of(
            createRule("R001", "1000", Severity.HIGH)
        );

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(transactions, rules);

        assertEquals(2, results.size());

        results.forEach(result ->
            assertTrue(result.breaches().isEmpty())
        );
    }

    // --------------------------------------------------
    // Empty input scenarios
    // --------------------------------------------------

    @Test
    void shouldReturnEmptyListWhenNoTransactionsAreProvided() {

        List<Rule> rules = List.of(
            createRule("R001", "1000", Severity.HIGH)
        );

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(List.of(), rules);

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldReturnEvaluationForEveryTransactionWhenRulesAreEmpty() {

        List<Transaction> transactions = List.of(
            createTransaction("TXN001", "15000"),
            createTransaction("TXN002", "500")
        );

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(transactions, List.of());

        assertEquals(2, results.size());

        results.forEach(result ->
            assertTrue(result.breaches().isEmpty())
        );
    }

    // --------------------------------------------------
    // Immutability tests
    // --------------------------------------------------

    @Test
    void shouldReturnImmutableEvaluationList() {

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(
                List.of(createTransaction("TXN001", "15000")),
                List.of(createRule("R001", "1000", Severity.HIGH))
            );

        assertThrows(
            UnsupportedOperationException.class,
            () -> results.clear()
        );
    }

    @Test
    void shouldReturnImmutableBreachList() {

        List<TransactionEvaluation> results =
            complianceEvaluator.evaluate(
                List.of(createTransaction("TXN001", "15000")),
                List.of(createRule("R001", "1000", Severity.HIGH))
            );

        List<Breach> breaches = results.get(0).breaches();

        assertFalse(breaches.isEmpty());

        assertThrows(
            UnsupportedOperationException.class,
            () -> breaches.clear()
        );
    }

    // --------------------------------------------------
    // Null input validation
    // --------------------------------------------------

    @Test
    void shouldThrowExceptionWhenTransactionsAreNull() {

        List<Rule> rules = List.of(
            createRule("R001", "1000", Severity.HIGH)
        );

        assertThrows(
            NullPointerException.class,
            () -> complianceEvaluator.evaluate(null, rules)
        );
    }

    @Test
    void shouldThrowExceptionWhenRulesAreNull() {

        List<Transaction> transactions = List.of(
            createTransaction("TXN001", "15000")
        );

        assertThrows(
            NullPointerException.class,
            () -> complianceEvaluator.evaluate(transactions, null)
        );
    }

    // --------------------------------------------------
    // Test data factories
    // --------------------------------------------------

    private Transaction createTransaction(
        String transactionId,
        String amount
    ) {
        return new Transaction(
            transactionId,
            Instant.parse("2024-01-15T23:30:00Z"),
            new BigDecimal(amount),
            "USD",
            "US",
            "CUST001",
            "PERSONAL",
            "WIRE_TRANSFER"
        );
    }

    private Rule createRule(
        String ruleId,
        String threshold,
        Severity severity
    ) {
        return new Rule(
            ruleId,
            "test_rule",
            RuleField.AMOUNT,
            RuleOperator.GREATER_THAN,
            threshold,
            severity
        );
    }

    private List<String> getBreachedRuleIds(
        TransactionEvaluation evaluation
    ) {
        return evaluation.breaches()
            .stream()
            .map(Breach::ruleId)
            .toList();
    }
}
