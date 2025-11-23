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
public class ProblemStatsDTO {
    private UUID problemId;
    private Integer totalAttempts;
    private Integer acceptedCount;
    private Float difficultyScore;
}












