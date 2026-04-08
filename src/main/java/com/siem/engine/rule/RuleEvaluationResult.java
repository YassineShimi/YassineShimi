package com.siem.engine.rule;

public class RuleEvaluationResult {

    private final RiskLevel riskLevel;
    private final double score;
    private final String reasoning;

    public RuleEvaluationResult(RiskLevel riskLevel, double score, String reasoning) {
        this.riskLevel = riskLevel;
        this.score = score;
        this.reasoning = reasoning;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public double getScore() {
        return score;
    }

    public String getReasoning() {
        return reasoning;
    }
}
