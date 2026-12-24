package com.fianceapp.api.airecommendation.application.service;

import com.fianceapp.api.airecommendation.application.exception.AiRecommendationException;
import com.fianceapp.api.airecommendation.application.gateway.RecommendationContextGateway;
import com.fianceapp.api.airecommendation.application.gateway.RecommendationGateway;
import com.fianceapp.api.airecommendation.application.model.AiRecommendationResponse;
import com.fianceapp.api.airecommendation.application.model.AssessmentExplanation;
import com.fianceapp.api.airecommendation.application.model.RecommendationContext;
import com.fianceapp.api.airecommendation.application.model.RecommendationTopic;
import com.fianceapp.api.airecommendation.application.repository.AiRecommendationRepository;
import com.fianceapp.api.airecommendation.application.usecase.AiRecommendationUseCase;
import com.fianceapp.api.airecommendation.domain.model.AiRecommendation;
import com.fianceapp.api.airecommendation.domain.model.AiRecommendationStatus;
import com.fianceapp.api.airecommendation.domain.model.RecommendationSuggestion;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import com.fianceapp.api.financialassessment.application.repository.FinancialAssessmentRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.fianceapp.api.airecommendation.application.exception.AiRecommendationException.Reason.RECOMMENDATION_IN_PROGRESS;
import static com.fianceapp.api.airecommendation.application.exception.AiRecommendationException.Reason.RECOMMENDATION_NOT_FOUND;

public class AiRecommendationService implements AiRecommendationUseCase {
    private static final Duration PROCESSING_TIMEOUT = Duration.ofMinutes(2);

    private final RecommendationContextGateway contexts;
    private final RecommendationGateway generator;
    private final AiRecommendationRepository recommendations;
    private final FinancialAssessmentRepository assessments;
    private final TransactionRunner transactions;
    private final Clock clock;

    public AiRecommendationService(RecommendationContextGateway contexts, RecommendationGateway generator,
                                   AiRecommendationRepository recommendations, FinancialAssessmentRepository assessments,
                                   TransactionRunner transactions, Clock clock) {
        this.contexts = contexts;
        this.generator = generator;
        this.recommendations = recommendations;
        this.assessments = assessments;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public AiRecommendationResponse generate(long userId, long assessmentId, boolean regenerate) {
        var context = contexts.getContext(userId, assessmentId);
        var attempt = transactions.required(() -> startOrReuse(userId, assessmentId, regenerate));
        if (attempt.status() == AiRecommendationStatus.COMPLETED) {
            return toResponse(attempt, context);
        }

        List<RecommendationSuggestion> suggestions;
        try {
            suggestions = generator.generate(RecommendationTopic.select(context));
        } catch (AiRecommendationException exception) {
            transactions.required(() -> finishIfCurrent(userId, attempt.fail(now())));
            throw exception;
        }

        var completed = transactions.required(() -> finishIfCurrent(userId, attempt.complete(suggestions, now())));
        if (completed == null) {
            throw new AiRecommendationException(RECOMMENDATION_IN_PROGRESS);
        }
        return toResponse(completed, context);
    }

    @Override
    public AiRecommendationResponse getLatestCompleted(long userId, long assessmentId) {
        var context = contexts.getContext(userId, assessmentId);
        return recommendations.findLatestCompletedByAssessmentId(assessmentId)
                .map(recommendation -> toResponse(recommendation, context))
                .orElseThrow(() -> new AiRecommendationException(RECOMMENDATION_NOT_FOUND));
    }

    private AiRecommendation startOrReuse(long userId, long assessmentId, boolean regenerate) {
        lockAssessment(userId, assessmentId);
        if (!regenerate) {
            var completed = recommendations.findLatestCompletedByAssessmentId(assessmentId);
            if (completed.isPresent()) {
                return completed.get();
            }
        }

        var now = now();
        recommendations.findLatestProcessingByAssessmentId(assessmentId).ifPresent(running -> {
            if (running.createdAt().isAfter(now.minus(PROCESSING_TIMEOUT))) {
                throw new AiRecommendationException(RECOMMENDATION_IN_PROGRESS);
            }
            recommendations.save(running.fail(now));
        });
        return recommendations.save(AiRecommendation.start(assessmentId, generator.modelName(),
                generator.promptVersion(), now));
    }

    private AiRecommendation finishIfCurrent(long userId, AiRecommendation result) {
        lockAssessment(userId, result.assessmentId());
        return recommendations.findLatestProcessingByAssessmentId(result.assessmentId())
                .filter(running -> running.id().equals(result.id()))
                .map(running -> recommendations.save(result))
                .orElse(null);
    }

    private void lockAssessment(long userId, long assessmentId) {
        assessments.findByIdAndUserIdForUpdate(assessmentId, userId).orElseThrow(AssessmentNotFoundException::new);
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
    }

    private static AiRecommendationResponse toResponse(AiRecommendation recommendation, RecommendationContext context) {
        return new AiRecommendationResponse(recommendation.id(), recommendation.assessmentId(),
                recommendation.completedAt(), AssessmentExplanation.from(context), recommendation.suggestions());
    }
}
