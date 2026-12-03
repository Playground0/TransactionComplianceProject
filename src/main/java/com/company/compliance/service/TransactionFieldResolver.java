package com.company.compliance.service;

import com.company.compliance.models.RuleField;
import com.company.compliance.models.Transaction;

import java.time.ZoneOffset;
import java.util.Objects;

public final class TransactionFieldResolver {
    public Object resolve(Transaction transaction, RuleField field) {
        Objects.requireNonNull(transaction, "transaction must not be null");
        Objects.requireNonNull(field, "field must not be null");

        return switch (field) {
            case AMOUNT -> transaction.amount();
            case CURRENCY -> transaction.currency();
            case COUNTRY -> transaction.country();
            case CUSTOMER_ID -> transaction.customerId();
            case ACCOUNT_TYPE -> transaction.accountType();
            case TRANSACTION_TYPE -> transaction.transactionType();
            case TRANSACTION_ID -> transaction.transactionId();
            case TIMESTAMP -> transaction.timestamp();
            case TIMESTAMP_HOUR -> transaction.timestamp().atOffset(ZoneOffset.UTC).getHour();
        };
    }
}
