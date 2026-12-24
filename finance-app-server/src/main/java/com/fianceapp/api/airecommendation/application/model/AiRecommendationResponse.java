package com.fianceapp.api.airecommendation.application.model;

import com.fianceapp.api.airecommendation.domain.model.RecommendationSuggestion;

import java.time.LocalDateTime;
import java.util.List;

public record AiRecommendationResponse(long id, long assessmentId, LocalDateTime completedAt,
                                       String explanation,
                                       List<RecommendationSuggestion> recommendations) {
    public AiRecommendationResponse {
        recommendations = List.copyOf(recommendations);
    }
}
