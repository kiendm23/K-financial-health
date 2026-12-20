package com.fianceapp.api.assessmentscoring.domain.service;

import com.fianceapp.api.assessmentscoring.domain.model.IndicatorScore;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration.Criterion;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CriterionScoreCalculator {
    private CriterionScoreCalculator() {
    }

    public static BigDecimal calculate(Criterion criterion, List<IndicatorScore> indicatorScores) {
        var rule = criterion.scoringRule();
        if (rule == null) {
            throw new IllegalArgumentException("Tiêu chí " + criterion.code() + " chưa có quy tắc chấm điểm");
        }

        var scoresByCode = matchScoresToIndicators(criterion, indicatorScores);
        if ("WEIGHTED_MEAN".equals(rule.ruleType()) && "WEIGHTED_MEAN_V1".equals(rule.implementationKey())) {
            return weightedMean(scoresByCode, rule.indicatorWeights());
        }
        if ("SINGLE_INDICATOR".equals(rule.ruleType())
                && "SINGLE_INDICATOR_SCORE_V1".equals(rule.implementationKey())) {
            BigDecimal score = scoresByCode.get(rule.indicatorCode());
            if (score == null) {
                throw new IllegalArgumentException("Thiếu điểm đã quy đổi của đặc trưng " + rule.indicatorCode());
            }
            return score;
        }
        throw new IllegalArgumentException("Quy tắc chấm điểm của tiêu chí " + criterion.code() + " chưa được hỗ trợ");
    }

    private static Map<String, BigDecimal> matchScoresToIndicators(Criterion criterion,
                                                                   List<IndicatorScore> indicatorScores) {
        var scoresById = new HashMap<Long, BigDecimal>();
        for (IndicatorScore score : indicatorScores) {
            long indicatorId = score.indicatorValue().modelIndicatorId();
            if (scoresById.putIfAbsent(indicatorId, score.normalizedScore()) != null) {
                throw new IllegalArgumentException("Có nhiều điểm đã quy đổi cho cùng đặc trưng " + indicatorId);
            }
        }

        var scoresByCode = new HashMap<String, BigDecimal>();
        for (var indicator : criterion.indicators()) {
            BigDecimal score = scoresById.remove(indicator.modelIndicatorId());
            if (score == null) {
                throw new IllegalArgumentException("Thiếu điểm đã quy đổi của đặc trưng " + indicator.code());
            }
            if (scoresByCode.putIfAbsent(indicator.code(), score) != null) {
                throw new IllegalArgumentException("Mã đặc trưng " + indicator.code() + " bị trùng trong tiêu chí");
            }
        }
        if (!scoresById.isEmpty()) {
            throw new IllegalArgumentException("Danh sách điểm có đặc trưng nằm ngoài tiêu chí " + criterion.code());
        }
        return scoresByCode;
    }

    private static BigDecimal weightedMean(Map<String, BigDecimal> scores, Map<String, BigDecimal> weights) {
        if (weights.size() < 2 || !weights.keySet().equals(scores.keySet())) {
            throw new IllegalArgumentException("Quy tắc kết hợp điểm cần tỷ lệ cho từng đặc trưng của tiêu chí");
        }

        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal criterionScore = BigDecimal.ZERO;
        for (var entry : weights.entrySet()) {
            BigDecimal weight = entry.getValue();
            if (weight.signum() <= 0) {
                throw new IllegalArgumentException("Tỷ lệ kết hợp của đặc trưng " + entry.getKey() + " phải lớn hơn 0");
            }
            totalWeight = totalWeight.add(weight);
            criterionScore = criterionScore.add(scores.get(entry.getKey()).multiply(weight));
        }
        if (totalWeight.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException("Tổng tỷ lệ kết hợp điểm đặc trưng phải bằng 1");
        }
        return criterionScore;
    }
}
