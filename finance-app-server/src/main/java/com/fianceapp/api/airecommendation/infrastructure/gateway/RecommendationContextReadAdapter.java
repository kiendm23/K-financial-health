package com.fianceapp.api.airecommendation.infrastructure.gateway;

import com.fianceapp.api.airecommendation.application.gateway.RecommendationContextGateway;
import com.fianceapp.api.airecommendation.application.model.RecommendationContext;
import com.fianceapp.api.assessmentscoring.application.usecase.AssessmentScoringUseCase;
import org.springframework.stereotype.Component;

@Component
public class RecommendationContextReadAdapter implements RecommendationContextGateway {
    private final AssessmentScoringUseCase scoring;

    public RecommendationContextReadAdapter(AssessmentScoringUseCase scoring) {
        this.scoring = scoring;
    }

    @Override
    public RecommendationContext getContext(long userId, long assessmentId) {
        var result = scoring.getResult(userId, assessmentId);
        var criteria = result.criteria().stream()
                .map(criterion -> new RecommendationContext.Criterion(criterion.name(), criterion.score(),
                        criterion.indicators().stream()
                                .map(indicator -> new RecommendationContext.Indicator(indicator.code(),
                                        indicator.unit(), indicator.numericValue(), indicator.normalizedScore()))
                                .toList()))
                .toList();
        return new RecommendationContext(criteria);
    }
}
