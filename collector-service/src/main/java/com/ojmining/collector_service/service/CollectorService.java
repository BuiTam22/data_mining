package com.ojmining.collector_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ojmining.collector_service.dto.UsageEventDTO;
import com.ojmining.collector_service.entity.ActivityLog;
import com.ojmining.collector_service.entity.UsageEvent;
import com.ojmining.collector_service.repository.ActivityLogRepository;
import com.ojmining.collector_service.repository.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CollectorService {
    private final UsageEventRepository usageEventRepository;
    private final ActivityLogRepository activityLogRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public UsageEvent collectUsageEvent(UsageEventDTO dto) {
        log.info("Collecting usage event: userId={}, eventType={}", dto.getUserId(), dto.getEventType());
        
        UsageEvent event = UsageEvent.builder()
                .userId(dto.getUserId())
                .problemId(dto.getProblemId())
                .eventType(dto.getEventType())
                .metadata(dto.getMetadata())
                .createdAt(LocalDateTime.now())
                .build();
        
        return usageEventRepository.save(event);
    }

    @Transactional
    public ActivityLog collectActivity(UUID userId, String action, UUID targetId, Map<String, Object> metadata) {
        log.info("Collecting activity: userId={}, action={}", userId, action);
        
        try {
            String metadataJson = objectMapper.writeValueAsString(metadata);
            ActivityLog log = ActivityLog.builder()
                    .userId(userId)
                    .action(action)
                    .targetId(targetId)
                    .metadata(metadataJson)
                    .createdAt(LocalDateTime.now())
                    .build();
            
            return activityLogRepository.save(log);
        } catch (Exception e) {
            log.error("Error collecting activity", e);
            throw new RuntimeException("Failed to collect activity", e);
        }
    }

    public List<UsageEvent> getUserEvents(UUID userId) {
        return usageEventRepository.findByUserIdAndDeletedAtIsNull(userId);
    }

    public List<ActivityLog> getUserActivities(UUID userId) {
        return activityLogRepository.findByUserIdAndDeletedAtIsNull(userId);
    }
}

