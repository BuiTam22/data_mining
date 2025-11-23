package com.ojmining.analyzer_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "problem_stats", schema = "analyzer")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemStats {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "problem_id", nullable = false, unique = true)
    private UUID problemId;

    @Column(name = "total_attempts")
    private Integer totalAttempts = 0;

    @Column(name = "accepted_count")
    private Integer acceptedCount = 0;

    @Column(name = "difficulty_score")
    private Float difficultyScore = 0.0f;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}












