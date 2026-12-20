package com.fianceapp.api.assessmentscoring.domain.model;

import java.math.BigDecimal;

public record IndicatorValue(long modelIndicatorId, BigDecimal numericValue) {
    public IndicatorValue {
        if (modelIndicatorId <= 0) {
            throw new IllegalArgumentException("ID cấu hình đặc trưng phải lớn hơn 0");
        }
        if (numericValue == null) {
            throw new IllegalArgumentException("Giá trị đặc trưng không được để trống");
        }
    }
}
