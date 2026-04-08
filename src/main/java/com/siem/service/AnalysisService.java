package com.siem.service;

import com.siem.engine.ai.AiService;
import com.siem.engine.correlation.CorrelationEngine;
import com.siem.engine.decision.DecisionEngine;
import com.siem.engine.rule.RuleEngine;
import com.siem.engine.rule.RuleEvaluationResult;
import com.siem.engine.scoring.RiskScoringService;
import com.siem.model.Alert;
import com.siem.model.Decision;
import com.siem.repository.DecisionRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AnalysisService {

    private final AlertService alertService;
    private final CorrelationEngine correlationEngine;
    private final RuleEngine ruleEngine;
    private final AiService aiService;
    private final RiskScoringService riskScoringService;
    private final DecisionEngine decisionEngine;
    private final DecisionRepository decisionRepository;

    public AnalysisService(AlertService alertService,
                           CorrelationEngine correlationEngine,
                           RuleEngine ruleEngine,
                           AiService aiService,
                           RiskScoringService riskScoringService,
                           DecisionEngine decisionEngine,
                           DecisionRepository decisionRepository) {
        this.alertService = alertService;
        this.correlationEngine = correlationEngine;
        this.ruleEngine = ruleEngine;
        this.aiService = aiService;
        this.riskScoringService = riskScoringService;
        this.decisionEngine = decisionEngine;
        this.decisionRepository = decisionRepository;
    }

    public List<Decision> analyzeLatestAlerts() {
        List<Alert> alerts = alertService.ingestFromElasticsearch();
        Map<String, List<Alert>> byIp = correlationEngine.groupBySourceIp(alerts);
        List<Decision> decisions = new ArrayList<>();

        for (Map.Entry<String, List<Alert>> entry : byIp.entrySet()) {
            String ip = entry.getKey();
            List<Alert> ipAlerts = entry.getValue();
            RuleEvaluationResult ruleResult = ruleEngine.evaluate(ip, ipAlerts);
            double aiScore = aiService.scoreIp(ip, ipAlerts);
            double finalScore = riskScoringService.combine(ruleResult.getScore(), aiScore);
            double confidence = riskScoringService.confidence(ruleResult.getScore(), aiScore);

            Decision decision = new Decision();
            decision.setIp(ip);
            decision.setRisk(decisionEngine.resolveRisk(finalScore).name());
            decision.setConfidence(confidence);
            decision.setAction(decisionEngine.resolveAction(ruleResult.getRiskLevel(), finalScore));
            decision.setRiskScore(finalScore);
            decision.setAiScore(aiScore);
            decision.setReasoning(ruleResult.getReasoning());
            decision.setCreatedAt(Instant.now());
            decisions.add(decision);
        }

        return decisionRepository.saveAll(decisions);
    }

    public List<Decision> getAllDecisions() {
        return decisionRepository.findAll();
    }
}
