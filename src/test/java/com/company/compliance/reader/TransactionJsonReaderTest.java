
package com.company.compliance.reader;

import com.company.compliance.models.Transaction;
import com.company.compliance.exception.InputValidationException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionJsonReaderTest {

    @TempDir
    Path tempDir;

    private ObjectMapper objectMapper;
    private TransactionJsonReader reader;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

        reader = new TransactionJsonReader(objectMapper);
    }

    // --------------------------------------------------
    // Valid input tests
    // --------------------------------------------------

    @Test
    void shouldReadTransactionsSuccessfully() throws IOException {

        Path file = writeJson(validJson());

        List<Transaction> transactions = reader.read(file);

        assertEquals(1, transactions.size());

        Transaction transaction = transactions.get(0);

        assertEquals("TXN001", transaction.transactionId());
        assertEquals(
            Instant.parse("2024-01-15T23:30:00Z"),
            transaction.timestamp()
        );
        assertEquals(
            0,
            new BigDecimal("15000.00")
                .compareTo(transaction.amount())
        );
        assertEquals("USD", transaction.currency());
        assertEquals("US", transaction.country());
        assertEquals("CUST001", transaction.customerId());
        assertEquals("PERSONAL", transaction.accountType());
        assertEquals("WIRE_TRANSFER", transaction.transactionType());
    }

    @Test
    void shouldPreserveTransactionOrder() throws IOException {

        String json = """
                {
                  "transactions": [
                    %s,
                    %s,
                    %s
                  ]
                }
                """.formatted(
            validTransaction("TXN001"),
            validTransaction("TXN002"),
            validTransaction("TXN003")
        );

        List<Transaction> transactions = reader.read(writeJson(json));

        assertEquals(
            List.of("TXN001", "TXN002", "TXN003"),
            transactions.stream()
                .map(Transaction::transactionId)
                .toList()
        );
    }

    @Test
    void shouldPreserveBigDecimalPrecision() throws IOException {

        String expectedAmount =
            "12345678901234567890.123456789";

        String json = validJson().replace(
            "15000.00",
            expectedAmount
        );

        List<Transaction> transactions =
            reader.read(writeJson(json));

        assertEquals(
            0,
            new BigDecimal(expectedAmount)
                .compareTo(transactions.get(0).amount())
        );
    }

    @Test
    void shouldAcceptEmptyTransactionsArray() throws IOException {

        Path file = writeJson("""
                {
                  "transactions": []
                }
                """);

        List<Transaction> transactions = reader.read(file);

        assertTrue(transactions.isEmpty());
    }

    @Test
    void shouldIgnoreUnknownTransactionProperties() throws IOException {

        String json = """
                {
                  "transactions": [
                    {
                      "transaction_id": "TXN001",
                      "timestamp": "2024-01-15T23:30:00Z",
                      "amount": 15000.00,
                      "currency": "USD",
                      "country": "US",
                      "customer_id": "CUST001",
                      "account_type": "PERSONAL",
                      "transaction_type": "WIRE_TRANSFER",
                      "additional_field": "unexpected"
                    }
                  ]
                }
                """;

        List<Transaction> transactions =
            reader.read(writeJson(json));

        assertEquals(1, transactions.size());
    }

    // --------------------------------------------------
    // Root validation tests
    // --------------------------------------------------

    @Test
    void shouldRejectInvalidJsonRoot() throws IOException {

        Path file = writeJson("[]");

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectMissingTransactionsProperty() throws IOException {

        Path file = writeJson("{}");

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectTransactionsPropertyWhenNotArray()
        throws IOException {

        Path file = writeJson("""
                {
                  "transactions": {}
                }
                """);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectNonObjectTransaction() throws IOException {

        Path file = writeJson("""
                {
                  "transactions": [null]
                }
                """);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectMalformedJson() throws IOException {

        Path file = writeJson("""
                {
                  "transactions": [
                    { "transaction_id": "TXN001"
                """);

        assertThrows(
            IOException.class,
            () -> reader.read(file)
        );
    }

    // --------------------------------------------------
    // Required field validation tests
    // --------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
        "transaction_id",
        "timestamp",
        "amount",
        "currency",
        "country",
        "customer_id",
        "account_type",
        "transaction_type"
    })
    void shouldRejectMissingRequiredFields(String field)
        throws IOException {

        JsonNode root = objectMapper.readTree(validJson());

        ObjectNode transactionNode =
            (ObjectNode) root.get("transactions").get(0);

        transactionNode.remove(field);

        Path file = writeJson(objectMapper.writeValueAsString(root));

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file),
            "Expected rejection for missing field: " + field
        );
    }

    @Test
    void shouldRejectBlankTransactionId() throws IOException {

        String json = validJson().replace(
            "\"transaction_id\": \"TXN001\"",
            "\"transaction_id\": \"   \""
        );

        Path file = writeJson(json);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectIncorrectTextFieldType() throws IOException {

        String json = validJson().replace(
            "\"transaction_id\": \"TXN001\"",
            "\"transaction_id\": 123"
        );

        Path file = writeJson(json);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectAmountWhenProvidedAsString()
        throws IOException {

        String json = validJson().replace(
            "\"amount\": 15000.00",
            "\"amount\": \"15000.00\""
        );

        Path file = writeJson(json);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectInvalidTimestamp() throws IOException {

        String json = validJson().replace(
            "2024-01-15T23:30:00Z",
            "INVALID_TIMESTAMP"
        );

        Path file = writeJson(json);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    // --------------------------------------------------
    // Duplicate ID validation
    // --------------------------------------------------

    @Test
    void shouldRejectDuplicateTransactionIds() throws IOException {

        String transaction = validTransaction("TXN001");

        String json = """
                {
                  "transactions": [
                    %s,
                    %s
                  ]
                }
                """.formatted(transaction, transaction);

        Path file = writeJson(json);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    // --------------------------------------------------
    // File handling tests
    // --------------------------------------------------

    @Test
    void shouldThrowIOExceptionWhenFileDoesNotExist() {

        Path missingFile =
            tempDir.resolve("missing-transactions.json");

        assertThrows(
            IOException.class,
            () -> reader.read(missingFile)
        );
    }

    // --------------------------------------------------
    // Immutability tests
    // --------------------------------------------------

    @Test
    void shouldReturnImmutableTransactionList()
        throws IOException {

        List<Transaction> transactions =
            reader.read(writeJson(validJson()));

        assertThrows(
            UnsupportedOperationException.class,
            () -> transactions.clear()
        );
    }

    // --------------------------------------------------
    // Test data helpers
    // --------------------------------------------------

    private Path writeJson(String json) throws IOException {

        Path file = tempDir.resolve("transactions.json");

        return Files.writeString(file, json);
    }

    private String validJson() {

        return """
                {
                  "transactions": [
                    %s
                  ]
                }
                """.formatted(validTransaction("TXN001"));
    }

    private String validTransaction(String transactionId) {

        return """
                {
                  "transaction_id": "%s",
                  "timestamp": "2024-01-15T23:30:00Z",
                  "amount": 15000.00,
                  "currency": "USD",
                  "country": "US",
                  "customer_id": "CUST001",
                  "account_type": "PERSONAL",
                  "transaction_type": "WIRE_TRANSFER"
                }
                """.formatted(transactionId);
    }
}
