package com.company.compliance.reader;

import com.company.compliance.models.Transaction;
import com.company.compliance.exception.InputValidationException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class TransactionJsonReader {

    private static final String TRANSACTION_FIELD = "transactions";

    private final ObjectMapper objectMapper;

    public TransactionJsonReader(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    public List<Transaction> read(Path filePath) throws IOException {

        Objects.requireNonNull(filePath, "filePath must not be null");

        JsonNode root;

        try (InputStream inputStream = Files.newInputStream(filePath)) {
            root = objectMapper.readTree(inputStream);
        }

        if (root == null || !root.isObject()) {
            throw new InputValidationException("JSON root must be an object");
        }

        JsonNode transactionsNodes = root.get(TRANSACTION_FIELD);

        if (transactionsNodes == null || !transactionsNodes.isArray()) {
            throw new InputValidationException("'transactions' must be a JSON array");
        }

        List<Transaction> transactions = new ArrayList<>();
        Set<String> transactionIds = new HashSet<>();

        for (int index = 0; index < transactionsNodes.size(); index++) {
            JsonNode transactionNode = transactionsNodes.get(index);

            if (!transactionNode.isObject()) {
                throw new InputValidationException("Transaction at position " + (index + 1) + " must be a JSON object");
            }

            Transaction transaction = parseTransaction(transactionNode, index + 1);

            if (!transactionIds.add(transaction.transactionId())) {
                throw new InputValidationException("Duplicate transaction id " + transaction.transactionId());
            }

            transactions.add(transaction);
        }


        return List.copyOf(transactions);
    }

    private Transaction parseTransaction(JsonNode node, int position) {
        String transactionId = requiredText(node, "transaction_id", position);
        Instant timestamp = parseTimestamp(requiredText(node, "timestamp", position), position);
        ;
        BigDecimal amount =
            requiredAmount(node, "amount", position);

        String currency =
            requiredText(node, "currency", position);

        String country =
            requiredText(node, "country", position);

        String customerId =
            requiredText(node, "customer_id", position);

        String accountType =
            requiredText(node, "account_type", position);

        String transactionType =
            requiredText(node, "transaction_type", position);

        return new Transaction(
            transactionId,
            timestamp,
            amount,
            currency,
            country,
            customerId,
            accountType,
            transactionType
        );
    }

    private String requiredText(
        JsonNode node,
        String field,
        int position
    ) {

        JsonNode value = node.get(field);

        if (value == null || !value.isTextual()
            || value.textValue().isBlank()) {

            throw new InputValidationException(
                "Transaction at position " + position
                    + ": field '" + field
                    + "' must be a non-blank string"
            );
        }

        return value.textValue();
    }

    private BigDecimal requiredAmount(
        JsonNode node,
        String field,
        int position
    ) {

        JsonNode value = node.get(field);

        if (value == null || !value.isNumber()) {
            throw new InputValidationException(
                "Transaction at position " + position
                    + ": field '" + field
                    + "' must be a number"
            );
        }

        return value.decimalValue();
    }

    private Instant parseTimestamp(
        String timestamp,
        int position
    ) {

        try {
            return Instant.parse(timestamp);
        } catch (DateTimeParseException exception) {

            throw new InputValidationException(
                "Transaction at position " + position
                    + ": invalid ISO-8601 timestamp: "
                    + timestamp,
                exception
            );
        }
    }

}
