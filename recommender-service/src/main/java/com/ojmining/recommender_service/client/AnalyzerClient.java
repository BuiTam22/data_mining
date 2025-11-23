package com.ojmining.recommender_service.client;

import com.ojmining.recommender_service.dto.ProblemStatsDTO;
import com.ojmining.recommender_service.dto.UserSummaryDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "analyzer-service", url = "http://localhost:8082")
public interface AnalyzerClient {
    @GetMapping("/api/analyzer/users/{userId}/summary")
    UserSummaryDTO getUserSummary(@PathVariable UUID userId);

    @GetMapping("/api/analyzer/problems/{problemId}/stats")
    ProblemStatsDTO getProblemStats(@PathVariable UUID problemId);
}












