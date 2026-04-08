package com.siem.engine.scoring;

import org.springframework.stereotype.Component;

@Component
public class RiskScoringService {

    public double combine(double ruleScore, double aiScore) {
        double combined = (ruleScore * 0.70) + (aiScore * 0.30);
        return Math.max(0.0, Math.min(1.0, combined));
    }

    public double confidence(double ruleScore, double aiScore) {
        double agreement = 1.0 - Math.abs(ruleScore - aiScore);
        double confidence = 0.60 + (agreement * 0.40);
        return Math.max(0.0, Math.min(1.0, confidence));
    }
}
