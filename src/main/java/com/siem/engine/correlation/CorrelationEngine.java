package com.siem.engine.correlation;

import com.siem.model.Alert;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CorrelationEngine {

    public Map<String, List<Alert>> groupBySourceIp(List<Alert> alerts) {
        Map<String, List<Alert>> grouped = new HashMap<>();
        for (Alert alert : alerts) {
            if (alert.getSourceIp() == null || alert.getSourceIp().isBlank()) {
                continue;
            }
            grouped.computeIfAbsent(alert.getSourceIp(), k -> new java.util.ArrayList<>()).add(alert);
        }
        return grouped;
    }
}
