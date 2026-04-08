package com.siem.controller;

import com.siem.model.Decision;
import com.siem.service.AnalysisService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<List<Decision>> analyze() {
        return ResponseEntity.ok(analysisService.analyzeLatestAlerts());
    }

    @GetMapping("/decisions")
    public ResponseEntity<List<Decision>> decisions() {
        return ResponseEntity.ok(analysisService.getAllDecisions());
    }
}
