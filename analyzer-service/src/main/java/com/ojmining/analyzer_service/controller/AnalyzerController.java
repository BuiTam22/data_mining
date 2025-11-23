package com.ojmining.analyzer_service.controller;

import com.ojmining.analyzer_service.dto.AssociationRuleDTO;
import com.ojmining.analyzer_service.dto.ClusterResultDTO;
import com.ojmining.analyzer_service.dto.FrequentPatternDTO;
import com.ojmining.analyzer_service.entity.ProblemStats;
import com.ojmining.analyzer_service.entity.UserSummary;
import com.ojmining.analyzer_service.service.AnalyzerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/analyzer")
@RequiredArgsConstructor
public class AnalyzerController {
    private final AnalyzerService analyzerService;

    @PostMapping("/users/{userId}/analyze")
    public ResponseEntity<String> analyzeUser(@PathVariable UUID userId) {
        analyzerService.analyzeUser(userId);
        return ResponseEntity.ok("User analysis completed");
    }

    @PostMapping("/problems/{problemId}/analyze")
    public ResponseEntity<String> analyzeProblem(@PathVariable UUID problemId) {
        analyzerService.analyzeProblem(problemId);
        return ResponseEntity.ok("Problem analysis completed");
    }

    @PostMapping("/jobs/daily")
    public ResponseEntity<String> runDailyAnalysis() {
        analyzerService.runDailyAnalysis();
        return ResponseEntity.ok("Daily analysis job started");
    }

    @GetMapping("/users/{userId}/summary")
    public ResponseEntity<UserSummary> getUserSummary(@PathVariable UUID userId) {
        UserSummary summary = analyzerService.getUserSummary(userId);
        if (summary == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/problems/{problemId}/stats")
    public ResponseEntity<ProblemStats> getProblemStats(@PathVariable UUID problemId) {
        ProblemStats stats = analyzerService.getProblemStats(problemId);
        if (stats == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(stats);
    }

    // ========== DATA MINING ENDPOINTS ==========

    /**
     * Association Rule Mining - Tìm luật kết hợp giữa các problems
     */
    @GetMapping("/mining/association-rules")
    public ResponseEntity<List<AssociationRuleDTO>> mineAssociationRules(
            @RequestParam(defaultValue = "0.1") float minSupport,
            @RequestParam(defaultValue = "0.5") float minConfidence) {
        List<AssociationRuleDTO> rules = analyzerService.mineAssociationRules(minSupport, minConfidence);
        return ResponseEntity.ok(rules);
    }

    /**
     * Clustering - Nhóm users theo behavior
     */
    @GetMapping("/mining/clusters")
    public ResponseEntity<List<ClusterResultDTO>> clusterUsers(
            @RequestParam(defaultValue = "3") int k) {
        List<ClusterResultDTO> clusters = analyzerService.clusterUsers(k);
        return ResponseEntity.ok(clusters);
    }

    /**
     * Frequent Pattern Mining - Tìm patterns thường xuyên
     */
    @GetMapping("/mining/frequent-patterns")
    public ResponseEntity<List<FrequentPatternDTO>> mineFrequentPatterns(
            @RequestParam(defaultValue = "0.1") float minSupport) {
        List<FrequentPatternDTO> patterns = analyzerService.mineFrequentPatterns(minSupport);
        return ResponseEntity.ok(patterns);
    }

    /**
     * Correlation Analysis - Phân tích tương quan giữa language và success rate
     */
    @GetMapping("/mining/language-correlation")
    public ResponseEntity<Map<String, Float>> analyzeLanguageCorrelation() {
        Map<String, Float> correlations = analyzerService.analyzeLanguageCorrelation();
        return ResponseEntity.ok(correlations);
    }
}

