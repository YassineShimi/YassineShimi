package com.siem.engine.rule;

import com.siem.model.Alert;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RuleEngine {

    public RuleEvaluationResult evaluate(String sourceIp, List<Alert> alertsForIp) {
        double score = 0.10;
        List<String> reasons = new ArrayList<>();

        boolean hasIcmp = alertsForIp.stream()
            .anyMatch(alert -> "ICMP".equalsIgnoreCase(alert.getProtocol()));
        if (hasIcmp) {
            score = Math.max(score, 0.25);
            reasons.add("ICMP traffic detected");
        }

        if (alertsForIp.size() >= 5) {
            score = Math.max(score, 0.60);
            reasons.add("Repeated alerts from same source IP");
        }

        long uniquePorts = alertsForIp.stream()
            .map(Alert::getDestinationPort)
            .filter(port -> port != null && port > 0)
            .distinct()
            .count();

        if (uniquePorts >= 3) {
            score = Math.max(score, 0.90);
            reasons.add("Multiple destination ports targeted");
        }

        RiskLevel riskLevel;
        if (score >= 0.85) {
            riskLevel = RiskLevel.HIGH;
        } else if (score >= 0.50) {
            riskLevel = RiskLevel.MEDIUM;
        } else {
            riskLevel = RiskLevel.LOW;
        }

        if (reasons.isEmpty()) {
            reasons.add("No specific rule triggered");
        }

        return new RuleEvaluationResult(riskLevel, score,
            String.join("; ", reasons) + " [ip=" + sourceIp + "]");
    }
}
