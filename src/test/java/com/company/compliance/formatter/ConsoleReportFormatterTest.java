
package com.company.compliance.formatter;

import com.company.compliance.models.Breach;
import com.company.compliance.models.Severity;
import com.company.compliance.models.Transaction;
import com.company.compliance.models.TransactionEvaluation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleReportFormatterTest {

    private ConsoleReportFormatter formatter;

    private static final String SEPARATOR = "    ";
    private static final String LINE_SEPARATOR = System.lineSeparator();

    @BeforeEach
    void setUp() {
        formatter = new ConsoleReportFormatter();
    }

    // --------------------------------------------------
    // Multiple breaches
    // --------------------------------------------------

    @Test
    void shouldFormatMultipleBreachesCorrectly() {

        TransactionEvaluation evaluation = createEvaluation(
            "TXN001",
            List.of(
                new Breach("R001", Severity.HIGH),
                new Breach("R003", Severity.MEDIUM),
                new Breach("R006", Severity.LOW)
            )
        );

        String result = formatter.format(List.of(evaluation));

        String expected =
            "Transaction" + SEPARATOR + "Breached Rules"
                + LINE_SEPARATOR
                + "TXN001" + SEPARATOR
                + "R001 (HIGH), R003 (MEDIUM), R006 (LOW)";

        assertEquals(expected, result);
    }

    // --------------------------------------------------
    // Single breach
    // --------------------------------------------------

    @Test
    void shouldFormatSingleBreachCorrectly() {

        TransactionEvaluation evaluation = createEvaluation(
            "TXN002",
            List.of(
                new Breach("R002", Severity.CRITICAL)
            )
        );

        String result = formatter.format(List.of(evaluation));

        String expected =
            "Transaction" + SEPARATOR + "Breached Rules"
                + LINE_SEPARATOR
                + "TXN002" + SEPARATOR
                + "R002 (CRITICAL)";

        assertEquals(expected, result);
    }

    // --------------------------------------------------
    // No breaches
    // --------------------------------------------------

    @Test
    void shouldDisplayNoneWhenTransactionHasNoBreaches() {

        TransactionEvaluation evaluation = createEvaluation(
            "TXN003",
            List.of()
        );

        String result = formatter.format(List.of(evaluation));

        String expected =
            "Transaction" + SEPARATOR + "Breached Rules"
                + LINE_SEPARATOR
                + "TXN003" + SEPARATOR + "none";

        assertEquals(expected, result);
    }

    // --------------------------------------------------
    // Multiple transactions
    // --------------------------------------------------

    @Test
    void shouldPreserveOriginalTransactionOrder() {

        List<TransactionEvaluation> evaluations = List.of(
            createEvaluation(
                "TXN003",
                List.of(new Breach("R001", Severity.HIGH))
            ),
            createEvaluation(
                "TXN001",
                List.of()
            ),
            createEvaluation(
                "TXN002",
                List.of(new Breach("R002", Severity.LOW))
            )
        );

        String result = formatter.format(evaluations);

        String expected =
            "Transaction" + SEPARATOR + "Breached Rules"
                + LINE_SEPARATOR
                + "TXN003" + SEPARATOR + "R001 (HIGH)"
                + LINE_SEPARATOR
                + "TXN001" + SEPARATOR + "none"
                + LINE_SEPARATOR
                + "TXN002" + SEPARATOR + "R002 (LOW)";

        assertEquals(expected, result);
    }

    // --------------------------------------------------
    // Empty evaluation list
    // --------------------------------------------------

    @Test
    void shouldReturnOnlyHeaderWhenEvaluationListIsEmpty() {

        String result = formatter.format(List.of());

        String expected = "Transaction" + SEPARATOR + "Breached Rules";

        assertEquals(expected, result);
    }

    // --------------------------------------------------
    // Null input
    // --------------------------------------------------

    @Test
    void shouldThrowExceptionWhenEvaluationListIsNull() {

        assertThrows(
            NullPointerException.class,
            () -> formatter.format(null)
        );
    }

    // --------------------------------------------------
    // Test data factory
    // --------------------------------------------------

    private TransactionEvaluation createEvaluation(
        String transactionId,
        List<Breach> breaches
    ) {

        Transaction transaction = new Transaction(
            transactionId,
            Instant.parse("2024-01-15T23:30:00Z"),
            new BigDecimal("15000.00"),
            "USD",
            "US",
            "CUST001",
            "PERSONAL",
            "WIRE_TRANSFER"
        );

        return new TransactionEvaluation(transaction, breaches);
    }
}
