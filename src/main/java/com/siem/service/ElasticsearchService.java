package com.siem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.siem.config.ApplicationProperties;
import com.siem.model.Alert;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ElasticsearchService {

    private static final Logger logger = LoggerFactory.getLogger(ElasticsearchService.class);

    private final WebClient elasticsearchWebClient;
    private final ApplicationProperties properties;

    public ElasticsearchService(@Qualifier("elasticsearchWebClient") WebClient elasticsearchWebClient,
                                ApplicationProperties properties) {
        this.elasticsearchWebClient = elasticsearchWebClient;
        this.properties = properties;
    }

    public List<Alert> fetchAlertEvents() {
        JsonNode root = elasticsearchWebClient.get()
            .uri(properties.getElasticsearch().getSearchPath())
            .retrieve()
            .bodyToMono(JsonNode.class)
            .block();

        if (root == null) {
            return List.of();
        }

        JsonNode hits = root.path("hits").path("hits");
        List<Alert> alerts = new ArrayList<>();
        if (hits.isArray()) {
            for (JsonNode hit : hits) {
                JsonNode source = hit.path("_source");
                alerts.add(toAlert(source, hit.path("_id").asText()));
            }
        }

        logger.info("Fetched {} alert events from Elasticsearch", alerts.size());
        return alerts;
    }

    private Alert toAlert(JsonNode source, String fallbackId) {
        Alert alert = new Alert();
        alert.setEventId(getText(source, "event.id", fallbackId));
        alert.setEventType(getText(source, "event_type", "alert"));
        alert.setSourceIp(getText(source, "src_ip", "unknown"));
        alert.setDestinationIp(getText(source, "dest_ip", "unknown"));
        alert.setDestinationPort(getInt(source, "dest_port", 0));
        alert.setProtocol(getText(source, "proto", "UNKNOWN"));
        alert.setCategory(getText(source, "alert.category", "uncategorized"));
        alert.setSignature(getText(source, "alert.signature", "unknown-signature"));
        alert.setSeverity(getInt(source, "alert.severity", 3));
        alert.setTimestamp(parseTimestamp(source.path("@timestamp").asText(null)));
        alert.setObservedPorts(alert.getDestinationPort() != null ? List.of(alert.getDestinationPort()) : List.of());
        return alert;
    }

    private String getText(JsonNode source, String path, String fallback) {
        JsonNode node = getPath(source, path);
        return node.isMissingNode() || node.isNull() || node.asText().isBlank() ? fallback : node.asText();
    }

    private Integer getInt(JsonNode source, String path, Integer fallback) {
        JsonNode node = getPath(source, path);
        return node.isMissingNode() || node.isNull() ? fallback : node.asInt(fallback);
    }

    private JsonNode getPath(JsonNode source, String dottedPath) {
        String[] keys = dottedPath.split("\\.");
        JsonNode current = source;
        for (String key : keys) {
            current = current.path(key);
        }
        return current;
    }

    private Instant parseTimestamp(String value) {
        if (value == null || value.isBlank()) {
            return Instant.now();
        }
        try {
            return Instant.parse(value);
        } catch (Exception ex) {
            return Instant.now();
        }
    }
}
