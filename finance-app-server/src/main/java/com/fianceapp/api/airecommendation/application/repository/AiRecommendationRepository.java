package com.fianceapp.api.airecommendation.application.repository;

import com.fianceapp.api.airecommendation.domain.model.AiRecommendation;

import java.util.Optional;

public interface AiRecommendationRepository {
    AiRecommendation save(AiRecommendation recommendation);

    Optional<AiRecommendation> findLatestCompletedByAssessmentId(long assessmentId);
    Optional<AiRecommendation> findLatestProcessingByAssessmentId(long assessmentId);
}
