package com.ojmining.collector_service.repository;

import com.ojmining.collector_service.entity.UsageEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface UsageEventRepository extends JpaRepository<UsageEvent, UUID> {
    List<UsageEvent> findByUserIdAndDeletedAtIsNull(UUID userId);
    
    List<UsageEvent> findByEventTypeAndDeletedAtIsNull(String eventType);
    
    @Query("SELECT ue FROM UsageEvent ue WHERE ue.deletedAt IS NULL AND ue.createdAt >= :since")
    List<UsageEvent> findRecentEvents(LocalDateTime since);
}












