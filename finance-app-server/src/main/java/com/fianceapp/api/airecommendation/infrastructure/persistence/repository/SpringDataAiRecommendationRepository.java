package com.fianceapp.api.airecommendation.infrastructure.persistence.repository;

import com.fianceapp.api.airecommendation.domain.model.AiRecommendationStatus;
import com.fianceapp.api.airecommendation.infrastructure.persistence.entity.AiRecommendationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataAiRecommendationRepository extends JpaRepository<AiRecommendationJpaEntity, Long> {
    Optional<AiRecommendationJpaEntity> findByIdAndAssessmentId(long id, long assessmentId);

    Optional<AiRecommendationJpaEntity> findFirstByAssessmentIdAndStatusOrderByCreatedAtDescIdDesc(
            long assessmentId, AiRecommendationStatus status);
}
