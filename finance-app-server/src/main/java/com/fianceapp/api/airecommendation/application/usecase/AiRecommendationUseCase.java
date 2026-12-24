package com.fianceapp.api.airecommendation.application.usecase;

import com.fianceapp.api.airecommendation.application.model.AiRecommendationResponse;

public interface AiRecommendationUseCase {
    AiRecommendationResponse generate(long userId, long assessmentId, boolean regenerate);

    AiRecommendationResponse getLatestCompleted(long userId, long assessmentId);
}
