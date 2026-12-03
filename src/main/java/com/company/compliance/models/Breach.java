package com.company.compliance.models;

import java.util.Objects;

/** A rule that was satisfied by a transaction and therefore breached. */
public record Breach(String ruleId, Severity severity) {
    public Breach {
        Objects.requireNonNull(ruleId, "ruleId must not be null");
        Objects.requireNonNull(severity, "severity must not be null");
    }

    public static Breach from(Rule rule) {
        Objects.requireNonNull(rule, "rule must not be null");
        return new Breach(rule.ruleId(), rule.severity());
    }
}
