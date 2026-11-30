package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Entity
@Table(name = "model_criteria", uniqueConstraints =
        @UniqueConstraint(name = "uk_model_criterion", columnNames = {"model_version_id", "criterion_id"}))
public class ModelCriterionJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_version_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_model_criterion_version"))
    private ScoringModelVersionJpaEntity modelVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criterion_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_model_criterion_definition"))
    private CriterionJpaEntity criterion;

    // Chưa có module ScoringRule; giữ FK hiện có trong DB và bảo toàn ID khi sửa trọng số.
    @Column(name = "scoring_rule_id")
    private Long scoringRuleId;

    @Column(name = "weight", precision = 12, scale = 10)
    private BigDecimal weight;

    protected ModelCriterionJpaEntity() {
    }

    public ModelCriterionJpaEntity(Long id, ScoringModelVersionJpaEntity modelVersion, CriterionJpaEntity criterion,
                                   Long scoringRuleId, BigDecimal weight) {
        this.id = id;
        this.modelVersion = modelVersion;
        this.criterion = criterion;
        this.scoringRuleId = scoringRuleId;
        this.weight = weight;
    }
}
