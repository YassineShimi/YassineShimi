package com.siem.service;

import com.siem.model.Alert;
import com.siem.repository.AlertRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AlertService {

    private final ElasticsearchService elasticsearchService;
    private final AlertRepository alertRepository;

    public AlertService(ElasticsearchService elasticsearchService, AlertRepository alertRepository) {
        this.elasticsearchService = elasticsearchService;
        this.alertRepository = alertRepository;
    }

    public List<Alert> ingestFromElasticsearch() {
        List<Alert> fetched = elasticsearchService.fetchAlertEvents();
        return alertRepository.saveAll(fetched);
    }

    public List<Alert> findAll() {
        return alertRepository.findAll();
    }
}
