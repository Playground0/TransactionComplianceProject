package com.company.compliance.models;

import java.util.List;
import java.util.Objects;

/** Result of evaluating all configured rules against one transaction. */
public record TransactionEvaluation(Transaction transaction, List<Breach> breaches) {
    public TransactionEvaluation {
        Objects.requireNonNull(transaction, "transaction must not be null");
        breaches = List.copyOf(Objects.requireNonNull(breaches, "breaches must not be null"));
    }
}
