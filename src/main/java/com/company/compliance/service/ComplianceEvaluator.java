package com.company.compliance.service;

import com.company.compliance.models.Breach;
import com.company.compliance.models.Rule;
import com.company.compliance.models.Transaction;
import com.company.compliance.models.TransactionEvaluation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class ComplianceEvaluator {

    private final RuleEvaluator ruleEvaluator;

    public ComplianceEvaluator(RuleEvaluator ruleEvaluator) {
        this.ruleEvaluator = Objects.requireNonNull(ruleEvaluator);
    }

    public List<TransactionEvaluation> evaluate(List<Transaction> transactions, List<Rule> rules) {

        Objects.requireNonNull(transactions, "transactions must not be null");
        Objects.requireNonNull(rules, "rules must not be null");

        List<Rule> sortedRules = rules.stream().sorted(Comparator.comparing(Rule::ruleId)).toList();
        List<TransactionEvaluation> evaluations = new ArrayList<>();

        for (Transaction transaction : transactions) {
            List<Breach> breaches = new ArrayList<>();

            for (Rule rule : sortedRules) {
                if (ruleEvaluator.evaluate(rule, transaction)) {
                    breaches.add(Breach.from(rule));
                }
            }

            evaluations.add(new TransactionEvaluation(transaction, breaches));

        }

        return List.copyOf(evaluations);

    }

}
