package com.ojmining.recommender_service.repository;

import com.ojmining.recommender_service.entity.RecommenderJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RecommenderJobRepository extends JpaRepository<RecommenderJob, UUID> {
}












