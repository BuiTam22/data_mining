package com.ojmining.recommender_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommendation_result", schema = "recommender")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResult {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "problem_id", nullable = false)
    private UUID problemId;

    @Column(name = "score")
    private Float score = 0.0f;

    @Column(name = "algorithm", length = 50)
    private String algorithm; // COLLAB_FILTERING, CONTENT_BASED

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}












