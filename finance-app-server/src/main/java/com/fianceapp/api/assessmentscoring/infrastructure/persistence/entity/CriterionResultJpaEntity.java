package com.fianceapp.api.assessmentscoring.infrastructure.persistence.entity;

import com.fianceapp.api.assessmentscoring.domain.model.CriterionScore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "criterion_results", uniqueConstraints =
        @UniqueConstraint(name = "uk_criterion_result", columnNames = {"assessment_id", "model_criterion_id"}))
public class CriterionResultJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "model_criterion_id", nullable = false)
    private Long modelCriterionId;

    @Column(name = "score", precision = 7, scale = 4)
    private BigDecimal score;

    @Column(name = "weight_used", precision = 12, scale = 10)
    private BigDecimal weightUsed;

    @Column(name = "weighted_score", precision = 16, scale = 14)
    private BigDecimal weightedScore;

    @Column(name = "calculation_status", nullable = false, length = 30)
    private String calculationStatus;

    @Column(name = "calculated_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime calculatedAt;

    public CriterionResultJpaEntity(long assessmentId, CriterionScore criterion, LocalDateTime calculatedAt) {
        this.assessmentId = assessmentId;
        this.modelCriterionId = criterion.modelCriterionId();
        this.score = criterion.score();
        this.weightUsed = criterion.weightUsed();
        this.weightedScore = criterion.weightedScore();
        this.calculationStatus = "SCORED";
        this.calculatedAt = calculatedAt;
    }
}
