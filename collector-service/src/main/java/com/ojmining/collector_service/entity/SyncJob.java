package com.ojmining.collector_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sync_job", schema = "collector")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncJob {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "source", nullable = false, length = 50)
    private String source; // "OJ", "Kafka", "MOCK"

    @Column(name = "status", nullable = false, length = 20)
    private String status; // SUCCESS, FAILED, RUNNING

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;
}












