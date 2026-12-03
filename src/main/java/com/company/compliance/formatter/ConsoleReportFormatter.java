package com.company.compliance.formatter;

import com.company.compliance.models.Breach;
import com.company.compliance.models.TransactionEvaluation;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class ConsoleReportFormatter {

    private static final String SEPARATOR = "    ";

    public String format(List<TransactionEvaluation> evaluations) {

        Objects.requireNonNull(evaluations, "evaluations must not be null");

        StringBuilder report = new StringBuilder();
        report.append("Transaction").append(SEPARATOR).append("Breached Rules");
        for (TransactionEvaluation evaluation : evaluations) {
            report.append(System.lineSeparator())
                .append(evaluation.transaction().transactionId())
                .append(SEPARATOR)
                .append(formatBreaches(evaluation.breaches()));

        }

        return report.toString();
    }

    private String formatBreaches(List<Breach> breaches) {
        if (breaches.isEmpty()) {
            return "none";
        }

        return breaches.stream()
            .map(breach -> breach.ruleId() + " (" + breach.severity() + ")")
            .collect(Collectors.joining(", "));
    }
}
