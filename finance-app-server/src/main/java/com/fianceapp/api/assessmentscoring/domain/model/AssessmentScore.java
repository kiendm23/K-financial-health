package com.fianceapp.api.assessmentscoring.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record AssessmentScore(long assessmentId, long modelVersionId, BigDecimal totalScore,
                               List<CriterionScore> criteria) {
    public AssessmentScore {
        if (assessmentId <= 0) {
            throw new IllegalArgumentException("ID kỳ đánh giá phải lớn hơn 0");
        }
        if (modelVersionId <= 0) {
            throw new IllegalArgumentException("ID phiên bản mô hình phải lớn hơn 0");
        }
        if (totalScore == null || totalScore.signum() < 0 || totalScore.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Điểm tổng phải nằm trong khoảng từ 0 đến 100");
        }
        criteria = List.copyOf(criteria);
    }
}
