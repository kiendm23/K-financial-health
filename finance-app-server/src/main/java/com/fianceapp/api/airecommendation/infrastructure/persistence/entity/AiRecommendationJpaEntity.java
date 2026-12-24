package com.fianceapp.api.airecommendation.infrastructure.persistence.entity;

import com.fianceapp.api.airecommendation.domain.model.AiRecommendationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_recommendations")
public class AiRecommendationJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_id", nullable = false, updatable = false)
    private Long assessmentId;

    @Column(name = "model_name", nullable = false, length = 150, updatable = false)
    private String modelName;

    @Column(name = "prompt_version", nullable = false, length = 50, updatable = false)
    private String promptVersion;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private AiRecommendationStatus status;

    @Column(name = "recommendation_text", columnDefinition = "TEXT")
    private String recommendationText;

    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @Column(name = "completed_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime completedAt;

    protected AiRecommendationJpaEntity() {
    }

    public AiRecommendationJpaEntity(long assessmentId, String modelName, String promptVersion,
                                     LocalDateTime createdAt) {
        this.assessmentId = assessmentId;
        this.modelName = modelName;
        this.promptVersion = promptVersion;
        this.createdAt = createdAt;
    }

    public void updateResult(AiRecommendationStatus status, String recommendationText, LocalDateTime completedAt) {
        this.status = status;
        this.recommendationText = recommendationText;
        this.completedAt = completedAt;
    }

    public Long getId() { return id; }
    public Long getAssessmentId() { return assessmentId; }
    public String getModelName() { return modelName; }
    public String getPromptVersion() { return promptVersion; }
    public AiRecommendationStatus getStatus() { return status; }
    public String getRecommendationText() { return recommendationText; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
