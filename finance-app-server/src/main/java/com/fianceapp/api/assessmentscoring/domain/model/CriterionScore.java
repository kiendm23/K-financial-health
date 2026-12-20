package com.fianceapp.api.assessmentscoring.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record CriterionScore(long modelCriterionId, BigDecimal score, BigDecimal weightUsed,
                             BigDecimal weightedScore, List<IndicatorScore> indicators) {
    public CriterionScore {
        if (modelCriterionId <= 0) {
            throw new IllegalArgumentException("ID cấu hình tiêu chí phải lớn hơn 0");
        }
        if (score == null || score.signum() < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Điểm tiêu chí phải nằm trong khoảng từ 0 đến 100");
        }
        if (weightUsed == null || weightUsed.signum() <= 0 || weightUsed.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Trọng số phải lớn hơn 0 và không vượt quá 1");
        }
        if (weightedScore == null || weightedScore.signum() < 0 || weightedScore.compareTo(score) > 0) {
            throw new IllegalArgumentException("Điểm đóng góp phải nằm trong khoảng từ 0 đến điểm tiêu chí");
        }
        indicators = List.copyOf(indicators);
    }
}
