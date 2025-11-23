package com.ojmining.analyzer_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_summary", schema = "analyzer")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "total_submission")
    private Integer totalSubmission = 0;

    @Column(name = "accepted_submission")
    private Integer acceptedSubmission = 0;

    @Column(name = "success_rate")
    private Float successRate = 0.0f;

    @Column(name = "favorite_lang", length = 50)
    private String favoriteLang;

    @Column(name = "skill_level", length = 50)
    private String skillLevel; // BEGINNER, INTERMEDIATE, ADVANCED

    @Column(name = "last_active")
    private LocalDateTime lastActive;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}












