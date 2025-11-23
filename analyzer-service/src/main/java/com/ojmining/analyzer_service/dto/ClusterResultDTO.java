package com.ojmining.analyzer_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClusterResultDTO {
    private Integer clusterId;
    private String clusterName; // BEGINNER, INTERMEDIATE, ADVANCED
    private List<UUID> userIds;
    private Integer userCount;
    private Float avgSuccessRate;
    private String description;
}

