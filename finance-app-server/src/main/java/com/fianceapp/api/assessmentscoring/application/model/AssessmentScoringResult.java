package com.fianceapp.api.assessmentscoring.application.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fianceapp.api.financialassessment.application.model.AssessmentGradeResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

public record AssessmentScoringResult(long assessmentId, LocalDateTime completedAt, BigDecimal totalScore,
                                      List<CriterionResult> criteria) {
    private static final int TOTAL_SCORE_SCALE = 0;
    private static final int DETAIL_SCORE_SCALE = 2;

    public AssessmentScoringResult {
        totalScore = roundScore(totalScore, TOTAL_SCORE_SCALE);
        criteria = List.copyOf(criteria);
    }

    @JsonProperty("grade")
    public AssessmentGradeResponse grade() {
        return AssessmentGradeResponse.fromRoundedScore(totalScore);
    }

    public record CriterionResult(long modelCriterionId, String code, String name, BigDecimal score,
                                  BigDecimal weightUsed, BigDecimal weightedScore, List<IndicatorResult> indicators) {
        public CriterionResult {
            score = roundScore(score, DETAIL_SCORE_SCALE);
            weightedScore = roundScore(weightedScore, DETAIL_SCORE_SCALE);
            indicators = List.copyOf(indicators);
        }
    }

    public record IndicatorResult(long modelIndicatorId, String code, String name, String unit,
                                   BigDecimal numericValue, BigDecimal normalizedScore) {
        public IndicatorResult {
            normalizedScore = roundScore(normalizedScore, DETAIL_SCORE_SCALE);
        }
    }

    private static BigDecimal roundScore(BigDecimal score, int scale) {
        return score == null ? null : score.setScale(scale, RoundingMode.HALF_UP);
    }
}
