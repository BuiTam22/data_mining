package com.ojmining.collector_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ojmining.collector_service.entity.ActivityLog;
import com.ojmining.collector_service.entity.SyncJob;
import com.ojmining.collector_service.entity.UsageEvent;
import com.ojmining.collector_service.repository.ActivityLogRepository;
import com.ojmining.collector_service.repository.SyncJobRepository;
import com.ojmining.collector_service.repository.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class MockDataService {
    private final UsageEventRepository usageEventRepository;
    private final ActivityLogRepository activityLogRepository;
    private final SyncJobRepository syncJobRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final List<String> EVENT_TYPES = Arrays.asList(
            "SUBMIT", "LOGIN", "VIEW_PROBLEM", "LOGOUT", "SUBMIT_SOLUTION"
    );

    private static final List<String> ACTIONS = Arrays.asList(
            "VIEW_PROBLEM_DETAIL", "COMMENT", "LIKE", "BOOKMARK", "SHARE"
    );

    private static final List<String> LANGUAGES = Arrays.asList(
            "JAVA", "PYTHON", "CPP", "C", "JAVASCRIPT"
    );

    private static final List<String> RESULTS = Arrays.asList(
            "ACCEPTED", "WRONG_ANSWER", "TIME_LIMIT_EXCEEDED", "RUNTIME_ERROR", "COMPILATION_ERROR"
    );

    @Transactional
    public void generateMockData(int numberOfUsers, int eventsPerUser) {
        log.info("Generating mock data for {} users with {} events each", numberOfUsers, eventsPerUser);
        
        SyncJob syncJob = SyncJob.builder()
                .source("MOCK")
                .status("RUNNING")
                .message("Generating mock data")
                .startedAt(LocalDateTime.now())
                .build();
        syncJob = syncJobRepository.save(syncJob);

        List<UUID> userIds = new ArrayList<>();
        List<UUID> problemIds = new ArrayList<>();

        // Generate user IDs
        for (int i = 0; i < numberOfUsers; i++) {
            userIds.add(UUID.randomUUID());
        }

        // Generate problem IDs
        for (int i = 0; i < 100; i++) {
            problemIds.add(UUID.randomUUID());
        }

        List<UsageEvent> events = new ArrayList<>();
        List<ActivityLog> logs = new ArrayList<>();

        Random random = new Random();

        for (UUID userId : userIds) {
            // Generate usage events
            for (int i = 0; i < eventsPerUser; i++) {
                String eventType = EVENT_TYPES.get(random.nextInt(EVENT_TYPES.size()));
                UUID problemId = problemIds.get(random.nextInt(problemIds.size()));

                Map<String, Object> metadata = new HashMap<>();
                if ("SUBMIT".equals(eventType) || "SUBMIT_SOLUTION".equals(eventType)) {
                    metadata.put("language", LANGUAGES.get(random.nextInt(LANGUAGES.size())));
                    metadata.put("result", RESULTS.get(random.nextInt(RESULTS.size())));
                    metadata.put("executionTime", random.nextInt(5000));
                    metadata.put("memoryUsed", random.nextInt(256000));
                }

                try {
                    String metadataJson = objectMapper.writeValueAsString(metadata);
                    UsageEvent event = UsageEvent.builder()
                            .userId(userId)
                            .problemId(problemId)
                            .eventType(eventType)
                            .metadata(metadataJson)
                            .createdAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                            .build();
                    events.add(event);
                } catch (Exception e) {
                    log.error("Error creating metadata JSON", e);
                }
            }

            // Generate activity logs
            for (int i = 0; i < eventsPerUser / 2; i++) {
                String action = ACTIONS.get(random.nextInt(ACTIONS.size()));
                UUID targetId = problemIds.get(random.nextInt(problemIds.size()));

                Map<String, Object> metadata = new HashMap<>();
                metadata.put("duration", random.nextInt(300));

                try {
                    String metadataJson = objectMapper.writeValueAsString(metadata);
                    ActivityLog log = ActivityLog.builder()
                            .userId(userId)
                            .action(action)
                            .targetId(targetId)
                            .metadata(metadataJson)
                            .createdAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                            .build();
                    logs.add(log);
                } catch (Exception e) {
                    log.error("Error creating metadata JSON", e);
                }
            }
        }

        usageEventRepository.saveAll(events);
        activityLogRepository.saveAll(logs);

        syncJob.setStatus("SUCCESS");
        syncJob.setFinishedAt(LocalDateTime.now());
        syncJob.setMessage(String.format("Generated %d events and %d activity logs", events.size(), logs.size()));
        syncJobRepository.save(syncJob);

        log.info("Mock data generation completed: {} events, {} logs", events.size(), logs.size());
    }
}












