package com.fianceapp.api.assessmentscoring.domain.service;

import com.fianceapp.api.assessmentscoring.domain.model.AssessmentScore;
import com.fianceapp.api.assessmentscoring.domain.model.CriterionScore;
import com.fianceapp.api.assessmentscoring.domain.model.IndicatorScore;
import com.fianceapp.api.assessmentscoring.domain.model.PeriodFinancialTotals;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration.Criterion;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration.Indicator;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringInputs;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public final class AssessmentScoreCalculator {
    private static final int SCORE_SCALE = 4;
    private static final int WEIGHT_SCALE = 10;

    private AssessmentScoreCalculator() {
    }

    public static AssessmentScore calculate(ScoringInputs inputs, ScoringConfiguration configuration) {
        if (inputs.modelVersionId() != configuration.modelVersionId()) {
            throw new IllegalArgumentException("Cấu hình chấm điểm phải thuộc phiên bản đã gắn với kỳ đánh giá");
        }
        validateWeights(configuration.criteria());

        var totals = PeriodFinancialTotals.from(inputs);
        var criterionScores = new ArrayList<CriterionScore>(configuration.criteria().size());
        BigDecimal totalScore = BigDecimal.ZERO;
        for (Criterion criterion : configuration.criteria()) {
            CriterionScore result = calculateCriterion(criterion, inputs, totals);
            criterionScores.add(result);
            totalScore = totalScore.add(result.weightedScore());
        }

        return new AssessmentScore(inputs.assessmentId(), inputs.modelVersionId(), roundScore(totalScore),
                criterionScores);
    }

    private static CriterionScore calculateCriterion(Criterion criterion, ScoringInputs inputs,
                                                      PeriodFinancialTotals totals) {
        List<IndicatorScore> indicators = criterion.indicators().stream()
                .map(indicator -> calculateIndicator(indicator, inputs, totals))
                .toList();
        BigDecimal score = roundScore(CriterionScoreCalculator.calculate(criterion, indicators));
        BigDecimal weightUsed = criterion.weight().setScale(WEIGHT_SCALE);
        BigDecimal weightedScore = score.multiply(weightUsed);
        return new CriterionScore(criterion.modelCriterionId(), score, weightUsed, weightedScore, indicators);
    }

    private static IndicatorScore calculateIndicator(Indicator indicator, ScoringInputs inputs,
                                                      PeriodFinancialTotals totals) {
        var value = IndicatorValueCalculator.calculate(indicator, inputs, totals);
        var result = IndicatorScoreCalculator.calculate(indicator, value);
        return new IndicatorScore(value, roundScore(result.normalizedScore()));
    }

    private static void validateWeights(List<Criterion> criteria) {
        var criterionIds = new HashSet<Long>();
        BigDecimal totalWeight = BigDecimal.ZERO;
        for (Criterion criterion : criteria) {
            if (!criterionIds.add(criterion.modelCriterionId())) {
                throw new IllegalArgumentException("Cấu hình bị trùng tiêu chí có ID " + criterion.modelCriterionId());
            }

            BigDecimal weight = criterion.weight();
            if (weight == null || weight.signum() <= 0 || weight.compareTo(BigDecimal.ONE) > 0
                    || weight.stripTrailingZeros().scale() > WEIGHT_SCALE) {
                throw new IllegalArgumentException("Trọng số AHP của tiêu chí " + criterion.code()
                        + " phải lớn hơn 0, không vượt quá 1 và có tối đa " + WEIGHT_SCALE + " chữ số thập phân có nghĩa");
            }
            totalWeight = totalWeight.add(weight);
        }
        if (totalWeight.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException("Tổng trọng số AHP của phiên bản phải bằng 1");
        }
    }

    private static BigDecimal roundScore(BigDecimal score) {
        return score.setScale(SCORE_SCALE, RoundingMode.HALF_UP);
    }
}
