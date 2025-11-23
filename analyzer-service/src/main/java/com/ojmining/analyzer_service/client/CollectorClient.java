package com.ojmining.analyzer_service.client;

import com.ojmining.analyzer_service.dto.UsageEventDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "collector-service", url = "http://localhost:8081")
public interface CollectorClient {
    @GetMapping("/api/collector/users/{userId}/events")
    List<UsageEventDTO> getUserEvents(@PathVariable UUID userId);
}












