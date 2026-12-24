package com.fianceapp.api.airecommendation.application.gateway;

import com.fianceapp.api.airecommendation.application.model.RecommendationContext;

public interface RecommendationContextGateway {
    RecommendationContext getContext(long userId, long assessmentId);
}
