package com.ojmining.recommender_service.service;

import com.ojmining.recommender_service.client.AnalyzerClient;
import com.ojmining.recommender_service.dto.ProblemStatsDTO;
import com.ojmining.recommender_service.dto.RecommendationDTO;
import com.ojmining.recommender_service.dto.UserSummaryDTO;
import com.ojmining.recommender_service.entity.Feedback;
import com.ojmining.recommender_service.entity.RecommendationResult;
import com.ojmining.recommender_service.entity.RecommenderJob;
import com.ojmining.recommender_service.repository.FeedbackRepository;
import com.ojmining.recommender_service.repository.RecommendationResultRepository;
import com.ojmining.recommender_service.repository.RecommenderJobRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommenderService {
    private final AnalyzerClient analyzerClient;
    private final RecommendationResultRepository recommendationResultRepository;
    private final RecommenderJobRepository recommenderJobRepository;
    private final FeedbackRepository feedbackRepository;

    @Transactional
    public List<RecommendationDTO> getRecommendations(UUID userId, int limit) {
        log.info("Getting recommendations for user: {}", userId);
        
        // Check for existing active recommendations
        List<RecommendationResult> existing = recommendationResultRepository
                .findActiveRecommendationsForUser(userId, LocalDateTime.now());
        
        if (!existing.isEmpty() && existing.size() >= limit) {
            return existing.stream()
                    .limit(limit)
                    .map(r -> RecommendationDTO.builder()
                            .problemId(r.getProblemId())
                            .score(r.getScore())
                            .algorithm(r.getAlgorithm())
                            .build())
                    .collect(Collectors.toList());
        }

        // Generate new recommendations
        return generateRecommendations(userId, limit);
    }

    private List<RecommendationDTO> generateRecommendations(UUID userId, int limit) {
        log.info("Generating new recommendations for user: {}", userId);
        
        RecommenderJob job = RecommenderJob.builder()
                .jobType("PREDICT")
                .status("RUNNING")
                .startedAt(LocalDateTime.now())
                .build();
        job = recommenderJobRepository.save(job);

        try {
            // Get user summary from analyzer
            UserSummaryDTO userSummary;
            try {
                userSummary = analyzerClient.getUserSummary(userId);
            } catch (FeignException.NotFound e) {
                log.warn("User summary not found for user: {}. User may need to be analyzed first.", userId);
                job.setStatus("FAILED");
                job.setMessage("User summary not found. Please analyze the user first.");
                job.setFinishedAt(LocalDateTime.now());
                recommenderJobRepository.save(job);
                return Collections.emptyList();
            }
            
            if (userSummary == null) {
                log.warn("User summary is null for user: {}", userId);
                job.setStatus("FAILED");
                job.setMessage("User summary not found");
                job.setFinishedAt(LocalDateTime.now());
                recommenderJobRepository.save(job);
                return Collections.emptyList();
            }

            // Try both Content-Based and Collaborative Filtering
            List<RecommendationDTO> contentBasedRecs = generateContentBasedRecommendations(userSummary, limit);
            List<RecommendationDTO> collaborativeRecs = generateCollaborativeFilteringRecommendations(userId, userSummary, limit);
            
            // Combine and deduplicate recommendations
            Map<UUID, RecommendationDTO> combinedRecs = new HashMap<>();
            
            // Add content-based recommendations
            for (RecommendationDTO rec : contentBasedRecs) {
                combinedRecs.put(rec.getProblemId(), rec);
            }
            
            // Add collaborative filtering recommendations with higher weight
            for (RecommendationDTO rec : collaborativeRecs) {
                if (combinedRecs.containsKey(rec.getProblemId())) {
                    // If exists, take the higher score
                    RecommendationDTO existing = combinedRecs.get(rec.getProblemId());
                    if (rec.getScore() > existing.getScore()) {
                        rec.setAlgorithm("HYBRID");
                        combinedRecs.put(rec.getProblemId(), rec);
                    }
                } else {
                    combinedRecs.put(rec.getProblemId(), rec);
                }
            }
            
            List<RecommendationDTO> recommendations = new ArrayList<>(combinedRecs.values());

            // Sort by score and limit
            recommendations.sort((a, b) -> Float.compare(b.getScore(), a.getScore()));
            List<RecommendationDTO> topRecommendations = recommendations.stream()
                    .limit(limit)
                    .collect(Collectors.toList());

            // Save recommendations
            List<RecommendationResult> results = topRecommendations.stream()
                    .map(rec -> RecommendationResult.builder()
                            .userId(userId)
                            .problemId(rec.getProblemId())
                            .score(rec.getScore())
                            .algorithm(rec.getAlgorithm())
                            .generatedAt(LocalDateTime.now())
                            .expiredAt(LocalDateTime.now().plusDays(7)) // Expire after 7 days
                            .build())
                    .collect(Collectors.toList());
            
            recommendationResultRepository.saveAll(results);

            job.setStatus("SUCCESS");
            job.setFinishedAt(LocalDateTime.now());
            job.setMessage(String.format("Generated %d recommendations", topRecommendations.size()));
            recommenderJobRepository.save(job);

            return topRecommendations;
        } catch (Exception e) {
            log.error("Error generating recommendations", e);
            job.setStatus("FAILED");
            job.setFinishedAt(LocalDateTime.now());
            job.setMessage("Error: " + e.getMessage());
            recommenderJobRepository.save(job);
            return Collections.emptyList();
        }
    }

    private float getTargetDifficulty(String skillLevel, Float successRate) {
        if (successRate == null) successRate = 0.0f;
        
        switch (skillLevel != null ? skillLevel : "BEGINNER") {
            case "BEGINNER":
                return 0.2f + successRate * 0.2f; // 0.2 - 0.4
            case "INTERMEDIATE":
                return 0.4f + successRate * 0.3f; // 0.4 - 0.7
            case "ADVANCED":
                return 0.7f + successRate * 0.3f; // 0.7 - 1.0
            default:
                return 0.5f;
        }
    }

    private List<RecommendationDTO> generateContentBasedRecommendations(UserSummaryDTO userSummary, int limit) {
        List<RecommendationDTO> recommendations = new ArrayList<>();
        
        // Mock problem IDs - in real implementation, fetch from problem service
        List<UUID> mockProblemIds = generateMockProblemIds(20);
        
        String skillLevel = userSummary.getSkillLevel();
        float targetDifficulty = getTargetDifficulty(skillLevel, userSummary.getSuccessRate());
        
        for (UUID problemId : mockProblemIds) {
            try {
                ProblemStatsDTO problemStats = analyzerClient.getProblemStats(problemId);
                
                if (problemStats != null) {
                    // Calculate recommendation score based on difficulty match
                    float difficultyMatch = 1.0f - Math.abs(problemStats.getDifficultyScore() - targetDifficulty);
                    float score = Math.max(0.0f, difficultyMatch);
                    
                    if (score > 0.3f) { // Only recommend if score is above threshold
                        recommendations.add(RecommendationDTO.builder()
                                .problemId(problemId)
                                .score(score)
                                .algorithm("CONTENT_BASED")
                                .build());
                    }
                } else {
                    // If no stats, assign default score
                    recommendations.add(RecommendationDTO.builder()
                            .problemId(problemId)
                            .score(0.5f)
                            .algorithm("CONTENT_BASED")
                            .build());
                }
            } catch (FeignException.NotFound e) {
                log.debug("Problem stats not found for problem: {}", problemId);
                // If no stats, assign default score
                recommendations.add(RecommendationDTO.builder()
                        .problemId(problemId)
                        .score(0.5f)
                        .algorithm("CONTENT_BASED")
                        .build());
            } catch (Exception e) {
                log.warn("Error fetching stats for problem: {}", problemId, e);
                // If error, assign default score
                recommendations.add(RecommendationDTO.builder()
                        .problemId(problemId)
                        .score(0.5f)
                        .algorithm("CONTENT_BASED")
                        .build());
            }
        }
        
        return recommendations;
    }

    /**
     * Collaborative Filtering - Gợi ý dựa trên users tương tự
     * Tìm users có skill level và success rate tương tự, sau đó recommend problems họ đã giải
     */
    private List<RecommendationDTO> generateCollaborativeFilteringRecommendations(
            UUID userId, UserSummaryDTO userSummary, int limit) {
        log.info("Generating collaborative filtering recommendations for user: {}", userId);
        
        List<RecommendationDTO> recommendations = new ArrayList<>();
        
        try {
            // Lấy tất cả user summaries từ analyzer
            // Trong thực tế, cần có endpoint để lấy tất cả users
            // Giả định: sử dụng feedback để tìm similar users
            
            // Tìm similar users dựa trên skill level và success rate
            // Đơn giản hóa: users cùng skill level và success rate gần nhau
            String targetSkillLevel = userSummary.getSkillLevel();
            Float targetSuccessRate = userSummary.getSuccessRate();
            
            // Lấy recommendations từ users tương tự thông qua feedback
            // Nếu có feedback tích cực từ users tương tự, recommend problem đó
            List<Feedback> positiveFeedbacks = feedbackRepository.findAll().stream()
                    .filter(f -> f.getIsHelpful() != null && f.getIsHelpful())
                    .collect(Collectors.toList());
            
            // Đếm số lần problem được recommend thành công
            Map<UUID, Integer> problemRecommendationCount = new HashMap<>();
            for (Feedback feedback : positiveFeedbacks) {
                RecommendationResult rec = recommendationResultRepository.findById(feedback.getRecommendationId())
                        .orElse(null);
                if (rec != null) {
                    problemRecommendationCount.put(
                        rec.getProblemId(),
                        problemRecommendationCount.getOrDefault(rec.getProblemId(), 0) + 1
                    );
                }
            }
            
            // Tạo recommendations dựa trên popularity từ similar users
            for (Map.Entry<UUID, Integer> entry : problemRecommendationCount.entrySet()) {
                UUID problemId = entry.getKey();
                int count = entry.getValue();
                
                // Score dựa trên số lần được recommend thành công
                float score = Math.min(1.0f, (float) count / 10.0f); // Normalize to 0-1
                
                if (score > 0.2f) { // Threshold
                    recommendations.add(RecommendationDTO.builder()
                            .problemId(problemId)
                            .score(score)
                            .algorithm("COLLABORATIVE_FILTERING")
                            .build());
                }
            }
            
            // Nếu không có đủ recommendations, thêm một số dựa trên skill level
            if (recommendations.size() < limit) {
                List<UUID> mockProblemIds = generateMockProblemIds(10);
                for (UUID problemId : mockProblemIds) {
                    if (recommendations.stream().noneMatch(r -> r.getProblemId().equals(problemId))) {
                        recommendations.add(RecommendationDTO.builder()
                                .problemId(problemId)
                                .score(0.4f) // Lower score for CF fallback
                                .algorithm("COLLABORATIVE_FILTERING")
                                .build());
                    }
                }
            }
            
        } catch (Exception e) {
            log.error("Error in collaborative filtering", e);
        }
        
        return recommendations;
    }

    private List<UUID> generateMockProblemIds(int count) {
        List<UUID> problemIds = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            problemIds.add(UUID.randomUUID());
        }
        return problemIds;
    }

    @Transactional
    public void saveFeedback(UUID userId, UUID recommendationId, Boolean isHelpful, String comment) {
        log.info("Saving feedback: userId={}, recommendationId={}, isHelpful={}", 
                userId, recommendationId, isHelpful);
        
        Feedback feedback = Feedback.builder()
                .userId(userId)
                .recommendationId(recommendationId)
                .isHelpful(isHelpful)
                .comment(comment)
                .createdAt(LocalDateTime.now())
                .build();
        
        feedbackRepository.save(feedback);
        log.info("Feedback saved successfully");
    }
}

