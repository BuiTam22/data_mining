package com.ojmining.recommender_service.controller;

import com.ojmining.recommender_service.dto.RecommendationDTO;
import com.ojmining.recommender_service.service.RecommenderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recommender")
@RequiredArgsConstructor
public class RecommenderController {
    private final RecommenderService recommenderService;

    @GetMapping("/users/{userId}/recommendations")
    public ResponseEntity<List<RecommendationDTO>> getRecommendations(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<RecommendationDTO> recommendations = recommenderService.getRecommendations(userId, limit);
        return ResponseEntity.ok(recommendations);
    }

    @PostMapping("/feedback")
    public ResponseEntity<String> submitFeedback(
            @RequestParam UUID userId,
            @RequestParam UUID recommendationId,
            @RequestParam Boolean isHelpful,
            @RequestParam(required = false) String comment) {
        recommenderService.saveFeedback(userId, recommendationId, isHelpful, comment);
        return ResponseEntity.ok("Feedback saved");
    }
}












