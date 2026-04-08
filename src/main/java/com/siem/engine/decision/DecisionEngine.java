package com.siem.engine.decision;

import com.siem.engine.rule.RiskLevel;
import org.springframework.stereotype.Component;

@Component
public class DecisionEngine {

    public String resolveAction(RiskLevel riskLevel, double finalScore) {
        if (riskLevel == RiskLevel.HIGH || finalScore >= 0.85) {
            return "ALERT_ADMIN";
        }
        if (riskLevel == RiskLevel.MEDIUM || finalScore >= 0.50) {
            return "MONITOR";
        }
        return "LOG_ONLY";
    }

    public RiskLevel resolveRisk(double finalScore) {
        if (finalScore >= 0.85) {
            return RiskLevel.HIGH;
        }
        if (finalScore >= 0.50) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}
