package com.fianceapp.api.financialassessment.infrastructure.persistence.entity;

import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "financial_assessments", indexes =
        @Index(name = "idx_assessment_user_created", columnList = "user_id, created_at"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FinancialAssessmentJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "model_version_id", nullable = false, updatable = false)
    private Long modelVersionId;

    @Column(name = "period_start", nullable = false, updatable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false, updatable = false)
    private LocalDate periodEnd;

    @Column(name = "data_cutoff_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime dataCutoffAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 30)
    private AssessmentStatus status;

    @Column(name = "total_score", precision = 7, scale = 4)
    private BigDecimal totalScore;

    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @Column(name = "completed_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime completedAt;

    public FinancialAssessmentJpaEntity(FinancialAssessment assessment) {
        this.userId = assessment.getUserId();
        this.modelVersionId = assessment.getModelVersionId();
        this.periodStart = assessment.getPeriodStart();
        this.periodEnd = assessment.getPeriodEnd();
        this.createdAt = assessment.getCreatedAt();
        updateProgress(assessment);
    }

    public void updateProgress(FinancialAssessment assessment) {
        this.dataCutoffAt = assessment.getDataCutoffAt();
        this.status = assessment.getStatus();
        this.totalScore = assessment.getTotalScore();
        this.completedAt = assessment.getCompletedAt();
    }
}
