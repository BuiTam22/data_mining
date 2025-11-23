package com.ojmining.analyzer_service.repository;

import com.ojmining.analyzer_service.entity.UserSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserSummaryRepository extends JpaRepository<UserSummary, UUID> {
    Optional<UserSummary> findByUserIdAndDeletedAtIsNull(UUID userId);
}












