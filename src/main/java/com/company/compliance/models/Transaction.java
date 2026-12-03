package com.company.compliance.models;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable representation of a transaction supplied for compliance evaluation.
 *
 * @param transactionId unique transaction identifier
 * @param timestamp transaction time as an absolute instant
 * @param amount transaction amount
 * @param currency ISO 4217 currency code
 * @param country ISO 3166 two-letter country code
 * @param customerId customer identifier
 * @param accountType account classification
 * @param transactionType transaction classification
 */
public record Transaction(
        String transactionId,
        Instant timestamp,
        BigDecimal amount,
        String currency,
        String country,
        String customerId,
        String accountType,
        String transactionType
) {
    public Transaction {
        transactionId = requireNonBlank(transactionId, "transactionId");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        currency = requireNonBlank(currency, "currency");
        country = requireNonBlank(country, "country");
        customerId = requireNonBlank(customerId, "customerId");
        accountType = requireNonBlank(accountType, "accountType");
        transactionType = requireNonBlank(transactionType, "transactionType");
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
