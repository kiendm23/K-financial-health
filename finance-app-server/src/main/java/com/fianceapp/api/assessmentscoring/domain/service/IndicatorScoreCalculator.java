package com.fianceapp.api.assessmentscoring.domain.service;

import com.fianceapp.api.assessmentscoring.domain.model.IndicatorScore;
import com.fianceapp.api.assessmentscoring.domain.model.IndicatorValue;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration.Indicator;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration.Point;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public final class IndicatorScoreCalculator {
    private static final BigDecimal MAX_SCORE = BigDecimal.valueOf(100);

    private IndicatorScoreCalculator() {
    }

    public static IndicatorScore calculate(Indicator indicator, IndicatorValue value) {
        if (indicator.modelIndicatorId() != value.modelIndicatorId()) {
            throw new IllegalArgumentException("Giá trị và cấu hình quy đổi phải thuộc cùng một đặc trưng");
        }

        var rule = indicator.scoringRule();
        if (rule == null || !"LINEAR_INTERPOLATION".equals(rule.ruleType())
                || !"LINEAR_INTERPOLATION_V1".equals(rule.implementationKey())) {
            throw new IllegalArgumentException("Đặc trưng " + indicator.code() + " cần quy tắc nội suy được hỗ trợ");
        }

        BigDecimal normalizedScore = interpolate(value.numericValue(), rule.points());
        return new IndicatorScore(value, normalizedScore);
    }

    private static BigDecimal interpolate(BigDecimal input, List<Point> points) {
        validatePoints(points);
        Point lower = points.getFirst();
        if (input.compareTo(lower.inputValue()) <= 0) {
            return lower.scoreValue();
        }

        for (int index = 1; index < points.size(); index++) {
            Point upper = points.get(index);
            int comparison = input.compareTo(upper.inputValue());
            if (comparison == 0) {
                return upper.scoreValue();
            }
            if (comparison < 0) {
                return interpolateBetween(input, lower, upper);
            }
            lower = upper;
        }

        return lower.scoreValue();
    }

    private static BigDecimal interpolateBetween(BigDecimal input, Point lower, Point upper) {
        BigDecimal inputOffset = input.subtract(lower.inputValue());
        BigDecimal inputRange = upper.inputValue().subtract(lower.inputValue());
        BigDecimal scoreChange = upper.scoreValue().subtract(lower.scoreValue());
        BigDecimal scoreOffset = inputOffset.multiply(scoreChange).divide(inputRange, MathContext.DECIMAL128);
        return lower.scoreValue().add(scoreOffset);
    }

    private static void validatePoints(List<Point> points) {
        if (points.size() < 2) {
            throw new IllegalArgumentException("Quy tắc nội suy cần ít nhất hai mốc quy đổi");
        }

        BigDecimal previousInput = null;
        for (Point point : points) {
            BigDecimal inputValue = point.inputValue();
            BigDecimal scoreValue = point.scoreValue();
            if (inputValue == null || (previousInput != null && inputValue.compareTo(previousInput) <= 0)) {
                throw new IllegalArgumentException("Giá trị đầu vào tại các mốc quy đổi phải tăng dần");
            }
            if (scoreValue == null || scoreValue.signum() < 0 || scoreValue.compareTo(MAX_SCORE) > 0) {
                throw new IllegalArgumentException("Điểm tại mỗi mốc quy đổi phải nằm trong khoảng từ 0 đến 100");
            }
            previousInput = inputValue;
        }
    }
}
