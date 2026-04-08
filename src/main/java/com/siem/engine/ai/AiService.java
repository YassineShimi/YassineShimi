package com.siem.engine.ai;

import com.siem.config.ApplicationProperties;
import com.siem.model.Alert;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    private final WebClient aiWebClient;
    private final ApplicationProperties properties;

    public AiService(@Qualifier("aiWebClient") WebClient aiWebClient, ApplicationProperties properties) {
        this.aiWebClient = aiWebClient;
        this.properties = properties;
    }

    public double scoreIp(String sourceIp, List<Alert> alerts) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("sourceIp", sourceIp);
        payload.put("alertCount", alerts.size());
        payload.put("protocols", alerts.stream().map(Alert::getProtocol).distinct().toList());

        try {
            AiScoreResponse response = aiWebClient.post()
                .uri(properties.getAi().getScoringPath())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(AiScoreResponse.class)
                .timeout(Duration.ofSeconds(2))
                .onErrorReturn(new AiScoreResponse(defaultHeuristic(alerts)))
                .block();
            if (response == null) {
                return defaultHeuristic(alerts);
            }
            return sanitize(response.getScore());
        } catch (Exception ex) {
            logger.warn("AI score fallback for {} due to: {}", sourceIp, ex.getMessage());
            return defaultHeuristic(alerts);
        }
    }

    private double defaultHeuristic(List<Alert> alerts) {
        long severe = alerts.stream().filter(a -> a.getSeverity() != null && a.getSeverity() <= 2).count();
        double ratio = alerts.isEmpty() ? 0.0 : ((double) severe / alerts.size());
        return sanitize(0.35 + (ratio * 0.5));
    }

    private double sanitize(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.5;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }

    public static class AiScoreResponse {
        private double score;

        public AiScoreResponse() {
        }

        public AiScoreResponse(double score) {
            this.score = score;
        }

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }
    }
}
