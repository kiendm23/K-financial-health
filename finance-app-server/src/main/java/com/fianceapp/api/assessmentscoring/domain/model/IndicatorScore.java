package com.fianceapp.api.assessmentscoring.domain.model;

import java.math.BigDecimal;

public record IndicatorScore(IndicatorValue indicatorValue, BigDecimal normalizedScore) {
    public IndicatorScore {
        if (indicatorValue == null) {
            throw new IllegalArgumentException("Cần có giá trị đặc trưng để ghi nhận điểm quy đổi");
        }
        if (normalizedScore == null || normalizedScore.signum() < 0
                || normalizedScore.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Điểm quy đổi phải nằm trong khoảng từ 0 đến 100");
        }
    }
}
