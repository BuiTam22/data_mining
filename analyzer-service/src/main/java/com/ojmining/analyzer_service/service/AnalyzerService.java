package com.ojmining.analyzer_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ojmining.analyzer_service.client.CollectorClient;
import com.ojmining.analyzer_service.dto.AssociationRuleDTO;
import com.ojmining.analyzer_service.dto.ClusterResultDTO;
import com.ojmining.analyzer_service.dto.FrequentPatternDTO;
import com.ojmining.analyzer_service.dto.UsageEventDTO;
import com.ojmining.analyzer_service.entity.AnalysisJob;
import com.ojmining.analyzer_service.entity.ProblemStats;
import com.ojmining.analyzer_service.entity.UserSummary;
import com.ojmining.analyzer_service.repository.AnalysisJobRepository;
import com.ojmining.analyzer_service.repository.ProblemStatsRepository;
import com.ojmining.analyzer_service.repository.UserSummaryRepository;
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
public class AnalyzerService {
    private final CollectorClient collectorClient;
    private final UserSummaryRepository userSummaryRepository;
    private final ProblemStatsRepository problemStatsRepository;
    private final AnalysisJobRepository analysisJobRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public void analyzeUser(UUID userId) {
        log.info("Analyzing user: {}", userId);
        
        List<UsageEventDTO> events = collectorClient.getUserEvents(userId);
        
        if (events.isEmpty()) {
            log.warn("No events found for user: {}", userId);
            return;
        }

        // Filter submission events
        List<UsageEventDTO> submissions = events.stream()
                .filter(e -> "SUBMIT".equals(e.getEventType()) || "SUBMIT_SOLUTION".equals(e.getEventType()))
                .collect(Collectors.toList());

        int totalSubmissions = submissions.size();
        int acceptedSubmissions = 0;
        Map<String, Integer> languageCount = new HashMap<>();
        LocalDateTime lastActive = null;

        for (UsageEventDTO event : submissions) {
            try {
                if (event.getMetadata() != null) {
                    Map<String, Object> metadata = objectMapper.readValue(event.getMetadata(), Map.class);
                    String result = (String) metadata.get("result");
                    if ("ACCEPTED".equals(result)) {
                        acceptedSubmissions++;
                    }
                    
                    String language = (String) metadata.get("language");
                    if (language != null) {
                        languageCount.put(language, languageCount.getOrDefault(language, 0) + 1);
                    }
                }
            } catch (Exception e) {
                log.error("Error parsing metadata for event: {}", event.getId(), e);
            }

            if (lastActive == null || event.getCreatedAt().isAfter(lastActive)) {
                lastActive = event.getCreatedAt();
            }
        }

        float successRate = totalSubmissions > 0 ? (float) acceptedSubmissions / totalSubmissions : 0.0f;
        String favoriteLang = languageCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        String skillLevel = determineSkillLevel(successRate, totalSubmissions);

        UserSummary summary = userSummaryRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElse(UserSummary.builder().userId(userId).build());

        summary.setTotalSubmission(totalSubmissions);
        summary.setAcceptedSubmission(acceptedSubmissions);
        summary.setSuccessRate(successRate);
        summary.setFavoriteLang(favoriteLang);
        summary.setSkillLevel(skillLevel);
        summary.setLastActive(lastActive);
        summary.setUpdatedAt(LocalDateTime.now());

        userSummaryRepository.save(summary);
        log.info("User analysis completed: userId={}, submissions={}, accepted={}, successRate={}", 
                userId, totalSubmissions, acceptedSubmissions, successRate);
    }

    @Transactional
    public void analyzeProblem(UUID problemId) {
        log.info("Analyzing problem: {}", problemId);
        
        // Get all events for this problem from collector
        // For now, we'll use a simplified approach
        // In real implementation, we'd need a method in CollectorClient to get events by problemId
        
        ProblemStats stats = problemStatsRepository.findByProblemIdAndDeletedAtIsNull(problemId)
                .orElse(ProblemStats.builder().problemId(problemId).build());

        // Mock calculation - in real implementation, fetch from collector
        stats.setTotalAttempts(stats.getTotalAttempts() + 1);
        stats.setLastUpdated(LocalDateTime.now());
        
        // Simple difficulty calculation based on acceptance rate
        if (stats.getTotalAttempts() > 0) {
            float acceptanceRate = (float) stats.getAcceptedCount() / stats.getTotalAttempts();
            stats.setDifficultyScore(1.0f - acceptanceRate); // Higher score = more difficult
        }

        problemStatsRepository.save(stats);
    }

    @Transactional
    public void runDailyAnalysis() {
        log.info("Running daily analysis job");
        
        AnalysisJob job = AnalysisJob.builder()
                .jobType("DAILY_ANALYSIS")
                .status("RUNNING")
                .startedAt(LocalDateTime.now())
                .build();
        job = analysisJobRepository.save(job);

        try {
            // In real implementation, we'd get all users from collector or a user service
            // For now, this is a placeholder
            log.info("Daily analysis completed");
            
            job.setStatus("SUCCESS");
            job.setFinishedAt(LocalDateTime.now());
            job.setMessage("Daily analysis completed successfully");
        } catch (Exception e) {
            log.error("Daily analysis failed", e);
            job.setStatus("FAILED");
            job.setFinishedAt(LocalDateTime.now());
            job.setMessage("Daily analysis failed: " + e.getMessage());
        }
        
        analysisJobRepository.save(job);
    }

    private String determineSkillLevel(float successRate, int totalSubmissions) {
        if (totalSubmissions < 10) {
            return "BEGINNER";
        } else if (successRate < 0.3) {
            return "BEGINNER";
        } else if (successRate < 0.7) {
            return "INTERMEDIATE";
        } else {
            return "ADVANCED";
        }
    }

    public UserSummary getUserSummary(UUID userId) {
        return userSummaryRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElse(null);
    }

    public ProblemStats getProblemStats(UUID problemId) {
        return problemStatsRepository.findByProblemIdAndDeletedAtIsNull(problemId)
                .orElse(null);
    }

    // ========== DATA MINING FUNCTIONS ==========

    /**
     * Association Rule Mining - Tìm luật kết hợp giữa các problems
     * Sử dụng thuật toán Apriori đơn giản
     */
    public List<AssociationRuleDTO> mineAssociationRules(float minSupport, float minConfidence) {
        log.info("Mining association rules with minSupport={}, minConfidence={}", minSupport, minConfidence);
        
        // Lấy tất cả user summaries để phân tích
        List<UserSummary> allUsers = userSummaryRepository.findAll().stream()
                .filter(u -> u.getDeletedAt() == null)
                .collect(Collectors.toList());
        
        if (allUsers.isEmpty()) {
            log.warn("No users found for association rule mining");
            return Collections.emptyList();
        }

        // Tạo transactions: mỗi user là một transaction, chứa danh sách problems đã giải
        Map<UUID, Set<UUID>> transactions = new HashMap<>();
        Map<UUID, Integer> problemFrequency = new HashMap<>();
        
        // Giả định: lấy problems từ events của mỗi user
        // Trong thực tế, cần lấy từ collector service
        for (UserSummary user : allUsers) {
            try {
                List<UsageEventDTO> events = collectorClient.getUserEvents(user.getUserId());
                Set<UUID> solvedProblems = events.stream()
                        .filter(e -> e.getProblemId() != null)
                        .filter(e -> "SUBMIT".equals(e.getEventType()) || "SUBMIT_SOLUTION".equals(e.getEventType()))
                        .map(UsageEventDTO::getProblemId)
                        .collect(Collectors.toSet());
                
                if (!solvedProblems.isEmpty()) {
                    transactions.put(user.getUserId(), solvedProblems);
                    solvedProblems.forEach(problemId -> 
                        problemFrequency.put(problemId, problemFrequency.getOrDefault(problemId, 0) + 1)
                    );
                }
            } catch (Exception e) {
                log.warn("Error fetching events for user: {}", user.getUserId(), e);
            }
        }

        int totalTransactions = transactions.size();
        if (totalTransactions == 0) {
            return Collections.emptyList();
        }

        // Tìm frequent itemsets (problems xuất hiện thường xuyên)
        Map<Set<UUID>, Integer> frequentItemsets = new HashMap<>();
        for (Map.Entry<UUID, Set<UUID>> entry : transactions.entrySet()) {
            Set<UUID> problems = entry.getValue();
            if (problems.size() >= 2) {
                // Tính support cho từng problem
                for (UUID problemId : problems) {
                    float support = (float) problemFrequency.getOrDefault(problemId, 0) / totalTransactions;
                    if (support >= minSupport) {
                        Set<UUID> itemset = new HashSet<>();
                        itemset.add(problemId);
                        frequentItemsets.put(itemset, problemFrequency.get(problemId));
                    }
                }
            }
        }

        // Tạo association rules từ frequent itemsets
        List<AssociationRuleDTO> rules = new ArrayList<>();
        for (Map.Entry<UUID, Set<UUID>> transaction : transactions.entrySet()) {
            Set<UUID> problems = transaction.getValue();
            if (problems.size() >= 2) {
                List<UUID> problemList = new ArrayList<>(problems);
                // Tạo rules: nếu user giải A và B, thì có thể giải C
                for (int i = 0; i < problemList.size() - 1; i++) {
                    for (int j = i + 1; j < problemList.size(); j++) {
                        UUID problemA = problemList.get(i);
                        UUID problemB = problemList.get(j);
                        
                        // Tính support và confidence
                        int supportCount = countTransactionsContaining(transactions, Set.of(problemA, problemB));
                        float support = (float) supportCount / totalTransactions;
                        
                        int antecedentCount = countTransactionsContaining(transactions, Set.of(problemA));
                        float confidence = antecedentCount > 0 ? (float) supportCount / antecedentCount : 0;
                        
                        if (support >= minSupport && confidence >= minConfidence) {
                            float lift = antecedentCount > 0 ? 
                                confidence / ((float) problemFrequency.getOrDefault(problemB, 0) / totalTransactions) : 0;
                            
                            rules.add(AssociationRuleDTO.builder()
                                    .antecedent(List.of(problemA))
                                    .consequent(List.of(problemB))
                                    .support(support)
                                    .confidence(confidence)
                                    .lift(lift)
                                    .build());
                        }
                    }
                }
            }
        }

        // Sắp xếp theo confidence giảm dần
        rules.sort((a, b) -> Float.compare(b.getConfidence(), a.getConfidence()));
        
        log.info("Found {} association rules", rules.size());
        return rules;
    }

    private int countTransactionsContaining(Map<UUID, Set<UUID>> transactions, Set<UUID> items) {
        return (int) transactions.values().stream()
                .filter(transaction -> transaction.containsAll(items))
                .count();
    }

    /**
     * K-Means Clustering - Nhóm users theo behavior
     * Đơn giản hóa: sử dụng skill level và success rate
     */
    public List<ClusterResultDTO> clusterUsers(int k) {
        log.info("Clustering users with k={}", k);
        
        List<UserSummary> allUsers = userSummaryRepository.findAll().stream()
                .filter(u -> u.getDeletedAt() == null && u.getSuccessRate() != null)
                .collect(Collectors.toList());
        
        if (allUsers.isEmpty()) {
            log.warn("No users found for clustering");
            return Collections.emptyList();
        }

        // Đơn giản hóa: nhóm theo skill level thay vì K-means thực sự
        Map<String, List<UserSummary>> clusters = allUsers.stream()
                .collect(Collectors.groupingBy(
                    u -> u.getSkillLevel() != null ? u.getSkillLevel() : "BEGINNER"
                ));

        List<ClusterResultDTO> results = new ArrayList<>();
        int clusterId = 0;
        
        for (Map.Entry<String, List<UserSummary>> entry : clusters.entrySet()) {
            String skillLevel = entry.getKey();
            List<UserSummary> users = entry.getValue();
            
            float avgSuccessRate = (float) users.stream()
                    .mapToDouble(u -> u.getSuccessRate() != null ? u.getSuccessRate() : 0.0)
                    .average()
                    .orElse(0.0);
            
            List<UUID> userIds = users.stream()
                    .map(UserSummary::getUserId)
                    .collect(Collectors.toList());
            
            String description = String.format(
                "Users with %s skill level. Average success rate: %.2f%%",
                skillLevel, avgSuccessRate * 100
            );
            
            results.add(ClusterResultDTO.builder()
                    .clusterId(clusterId++)
                    .clusterName(skillLevel)
                    .userIds(userIds)
                    .userCount(userIds.size())
                    .avgSuccessRate(avgSuccessRate)
                    .description(description)
                    .build());
        }

        log.info("Created {} clusters", results.size());
        return results;
    }

    /**
     * Frequent Pattern Mining - Tìm patterns thường xuyên
     * Tìm các problems được giải thường xuyên cùng nhau
     */
    public List<FrequentPatternDTO> mineFrequentPatterns(float minSupport) {
        log.info("Mining frequent patterns with minSupport={}", minSupport);
        
        List<UserSummary> allUsers = userSummaryRepository.findAll().stream()
                .filter(u -> u.getDeletedAt() == null)
                .collect(Collectors.toList());
        
        if (allUsers.isEmpty()) {
            return Collections.emptyList();
        }

        // Đếm frequency của từng problem
        Map<UUID, Integer> problemFrequency = new HashMap<>();
        Map<Set<UUID>, Integer> pairFrequency = new HashMap<>();
        int totalUsers = 0;

        for (UserSummary user : allUsers) {
            try {
                List<UsageEventDTO> events = collectorClient.getUserEvents(user.getUserId());
                Set<UUID> solvedProblems = events.stream()
                        .filter(e -> e.getProblemId() != null)
                        .filter(e -> "SUBMIT".equals(e.getEventType()) || "SUBMIT_SOLUTION".equals(e.getEventType()))
                        .map(UsageEventDTO::getProblemId)
                        .collect(Collectors.toSet());
                
                if (!solvedProblems.isEmpty()) {
                    totalUsers++;
                    // Đếm single items
                    solvedProblems.forEach(problemId -> 
                        problemFrequency.put(problemId, problemFrequency.getOrDefault(problemId, 0) + 1)
                    );
                    
                    // Đếm pairs
                    List<UUID> problemList = new ArrayList<>(solvedProblems);
                    for (int i = 0; i < problemList.size() - 1; i++) {
                        for (int j = i + 1; j < problemList.size(); j++) {
                            Set<UUID> pair = Set.of(problemList.get(i), problemList.get(j));
                            pairFrequency.put(pair, pairFrequency.getOrDefault(pair, 0) + 1);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Error fetching events for user: {}", user.getUserId(), e);
            }
        }

        List<FrequentPatternDTO> patterns = new ArrayList<>();
        
        // Single items
        for (Map.Entry<UUID, Integer> entry : problemFrequency.entrySet()) {
            float support = (float) entry.getValue() / totalUsers;
            if (support >= minSupport) {
                patterns.add(FrequentPatternDTO.builder()
                        .items(List.of(entry.getKey()))
                        .frequency(entry.getValue())
                        .support(support)
                        .patternType("SINGLE")
                        .build());
            }
        }
        
        // Pairs
        for (Map.Entry<Set<UUID>, Integer> entry : pairFrequency.entrySet()) {
            float support = (float) entry.getValue() / totalUsers;
            if (support >= minSupport) {
                patterns.add(FrequentPatternDTO.builder()
                        .items(new ArrayList<>(entry.getKey()))
                        .frequency(entry.getValue())
                        .support(support)
                        .patternType("PAIR")
                        .build());
            }
        }

        // Sắp xếp theo frequency giảm dần
        patterns.sort((a, b) -> Integer.compare(b.getFrequency(), a.getFrequency()));
        
        log.info("Found {} frequent patterns", patterns.size());
        return patterns;
    }

    /**
     * Correlation Analysis - Phân tích tương quan giữa language và success rate
     */
    public Map<String, Float> analyzeLanguageCorrelation() {
        log.info("Analyzing language correlation with success rate");
        
        List<UserSummary> allUsers = userSummaryRepository.findAll().stream()
                .filter(u -> u.getDeletedAt() == null && u.getFavoriteLang() != null)
                .collect(Collectors.toList());
        
        Map<String, List<Float>> languageSuccessRates = new HashMap<>();
        
        for (UserSummary user : allUsers) {
            String lang = user.getFavoriteLang();
            if (user.getSuccessRate() != null) {
                languageSuccessRates.computeIfAbsent(lang, k -> new ArrayList<>())
                        .add(user.getSuccessRate());
            }
        }
        
        Map<String, Float> correlations = new HashMap<>();
        for (Map.Entry<String, List<Float>> entry : languageSuccessRates.entrySet()) {
            List<Float> rates = entry.getValue();
            float avgRate = (float) rates.stream()
                    .mapToDouble(Float::doubleValue)
                    .average()
                    .orElse(0.0);
            correlations.put(entry.getKey(), avgRate);
        }
        
        log.info("Language correlation analysis completed");
        return correlations;
    }
}












