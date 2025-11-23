package com.ojmining.recommender_service.repository;

import com.ojmining.recommender_service.entity.RecommendationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface RecommendationResultRepository extends JpaRepository<RecommendationResult, UUID> {
    @Query("SELECT r FROM RecommendationResult r WHERE r.userId = :userId " +
           "AND r.deletedAt IS NULL " +
           "AND (r.expiredAt IS NULL OR r.expiredAt > :now) " +
           "ORDER BY r.score DESC")
    List<RecommendationResult> findActiveRecommendationsForUser(UUID userId, LocalDateTime now);
}












