package com.fianceapp.api.airecommendation.application.gateway;

import com.fianceapp.api.airecommendation.application.model.RecommendationTopic;
import com.fianceapp.api.airecommendation.domain.model.RecommendationSuggestion;

import java.util.List;

public interface RecommendationGateway {
    String modelName();
    String promptVersion();
    List<RecommendationSuggestion> generate(List<RecommendationTopic> topics);
}
