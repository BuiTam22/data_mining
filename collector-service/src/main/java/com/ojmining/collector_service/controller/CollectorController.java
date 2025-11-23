package com.ojmining.collector_service.controller;

import com.ojmining.collector_service.dto.UsageEventDTO;
import com.ojmining.collector_service.entity.ActivityLog;
import com.ojmining.collector_service.entity.UsageEvent;
import com.ojmining.collector_service.service.CollectorService;
import com.ojmining.collector_service.service.MockDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/collector")
@RequiredArgsConstructor
public class CollectorController {
    private final CollectorService collectorService;
    private final MockDataService mockDataService;

    @PostMapping("/events")
    public ResponseEntity<UsageEvent> collectEvent(@RequestBody UsageEventDTO dto) {
        UsageEvent event = collectorService.collectUsageEvent(dto);
        return ResponseEntity.ok(event);
    }

    @PostMapping("/activities")
    public ResponseEntity<ActivityLog> collectActivity(
            @RequestParam UUID userId,
            @RequestParam String action,
            @RequestParam(required = false) UUID targetId,
            @RequestBody(required = false) Map<String, Object> metadata) {
        if (metadata == null) {
            metadata = Map.of();
        }
        ActivityLog log = collectorService.collectActivity(userId, action, targetId, metadata);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/users/{userId}/events")
    public ResponseEntity<List<UsageEvent>> getUserEvents(@PathVariable UUID userId) {
        return ResponseEntity.ok(collectorService.getUserEvents(userId));
    }

    @GetMapping("/users/{userId}/activities")
    public ResponseEntity<List<ActivityLog>> getUserActivities(@PathVariable UUID userId) {
        return ResponseEntity.ok(collectorService.getUserActivities(userId));
    }

    @PostMapping("/mock/generate")
    public ResponseEntity<String> generateMockData(
            @RequestParam(defaultValue = "50") int users,
            @RequestParam(defaultValue = "100") int eventsPerUser) {
        mockDataService.generateMockData(users, eventsPerUser);
        return ResponseEntity.ok("Mock data generated successfully");
    }
}












