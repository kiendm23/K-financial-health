package com.fianceapp.api.assessmentscoring.infrastructure.persistence.entity;

import com.fianceapp.api.assessmentscoring.application.exception.AssessmentScoringDataException;
import com.fianceapp.api.assessmentscoring.domain.model.IndicatorScore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "indicator_results", uniqueConstraints =
        @UniqueConstraint(name = "uk_indicator_result", columnNames = {"criterion_result_id", "model_indicator_id"}))
public class IndicatorResultJpaEntity {
    private static final int VALUE_PRECISION = 30;
    private static final int VALUE_SCALE = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "criterion_result_id", nullable = false)
    private Long criterionResultId;

    @Column(name = "model_indicator_id", nullable = false)
    private Long modelIndicatorId;

    @Column(name = "numeric_value", precision = VALUE_PRECISION, scale = VALUE_SCALE)
    private BigDecimal numericValue;

    @Column(name = "normalized_score", precision = 7, scale = 4)
    private BigDecimal normalizedScore;

    @Column(name = "calculation_status", nullable = false, length = 30)
    private String calculationStatus;

    public IndicatorResultJpaEntity(long criterionResultId, IndicatorScore indicator) {
        var value = indicator.indicatorValue();
        BigDecimal roundedValue = value.numericValue().setScale(VALUE_SCALE, RoundingMode.HALF_UP);
        if (roundedValue.precision() > VALUE_PRECISION) {
            throw new AssessmentScoringDataException("Giá trị đo của một đặc trưng vượt giới hạn lưu kết quả.");
        }

        this.criterionResultId = criterionResultId;
        this.modelIndicatorId = value.modelIndicatorId();
        this.numericValue = roundedValue;
        this.normalizedScore = indicator.normalizedScore();
        this.calculationStatus = "CALCULATED";
    }
}
