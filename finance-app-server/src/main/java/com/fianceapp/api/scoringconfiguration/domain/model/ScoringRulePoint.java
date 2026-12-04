package com.fianceapp.api.scoringconfiguration.domain.model;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public final class ScoringRulePoint {
    private final Long id;
    private final BigDecimal inputValue;
    private final BigDecimal scoreValue;

    public ScoringRulePoint(BigDecimal inputValue, BigDecimal scoreValue) {
        this(null, inputValue, scoreValue);
    }

    public ScoringRulePoint(Long id, BigDecimal inputValue, BigDecimal scoreValue) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID điểm neo phải lớn hơn 0");
        }
        requireDecimal(inputValue, 20, 10, "Giá trị đầu vào của điểm neo");
        requireDecimal(scoreValue, 3, 4, "Điểm số của điểm neo");
        if (scoreValue.compareTo(BigDecimal.ZERO) < 0 || scoreValue.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Điểm số của điểm neo phải nằm trong khoảng 0 đến 100");
        }
        this.id = id;
        this.inputValue = inputValue;
        this.scoreValue = scoreValue;
    }

    private static void requireDecimal(BigDecimal value, int integerDigits, int fractionDigits, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " không được null");
        }
        BigDecimal normalized = value.stripTrailingZeros();
        long actualIntegerDigits = (long) normalized.precision() - normalized.scale();
        if (normalized.scale() > fractionDigits || actualIntegerDigits > integerDigits) {
            throw new IllegalArgumentException(field + " chỉ được có tối đa " + integerDigits
                    + " chữ số phần nguyên và " + fractionDigits + " chữ số thập phân có nghĩa");
        }
    }
}
