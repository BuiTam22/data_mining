package com.ojmining.analyzer_service.repository;

import com.ojmining.analyzer_service.entity.ProblemStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProblemStatsRepository extends JpaRepository<ProblemStats, UUID> {
    Optional<ProblemStats> findByProblemIdAndDeletedAtIsNull(UUID problemId);
}












