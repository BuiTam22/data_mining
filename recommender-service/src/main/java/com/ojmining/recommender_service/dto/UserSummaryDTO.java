package com.ojmining.recommender_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDTO {
    private UUID userId;
    private Integer totalSubmission;
    private Integer acceptedSubmission;
    private Float successRate;
    private String favoriteLang;
    private String skillLevel;
}












