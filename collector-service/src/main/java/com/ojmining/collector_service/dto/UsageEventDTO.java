package com.ojmining.collector_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsageEventDTO {
    private UUID userId;
    private UUID problemId;
    private String eventType;
    private String metadata;
}












