package com.ojmining.recommender_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recommender_job", schema = "recommender")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommenderJob {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "model_name", length = 100)
    private String modelName;

    @Column(name = "job_type", length = 50)
    private String jobType; // RETRAIN, PREDICT

    @Column(name = "accuracy")
    private Float accuracy;

    @Column(name = "status", nullable = false, length = 20)
    private String status; // SUCCESS, FAILED, RUNNING

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;
}












