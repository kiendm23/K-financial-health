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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Getter
@Entity
@Table(name = "model_indicators", uniqueConstraints =
        @UniqueConstraint(name = "uk_model_indicator", columnNames = {"model_criterion_id", "indicator_id"}))
public class ModelIndicatorJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_criterion_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_model_indicator_criterion"))
    private ModelCriterionJpaEntity modelCriterion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "indicator_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_model_indicator_definition"))
    private IndicatorJpaEntity indicator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formula_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_model_indicator_formula"))
    private FormulaJpaEntity formula;

    @Column(name = "scoring_rule_id")
    private Long scoringRuleId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "formula_parameters", columnDefinition = "JSON")
    private Map<String, Object> formulaParameters;

    protected ModelIndicatorJpaEntity() {
    }

    public ModelIndicatorJpaEntity(Long id, ModelCriterionJpaEntity modelCriterion, IndicatorJpaEntity indicator,
                                   FormulaJpaEntity formula, Long scoringRuleId, Map<String, Object> formulaParameters) {
        this.id = id;
        this.modelCriterion = modelCriterion;
        this.indicator = indicator;
        this.formula = formula;
        this.scoringRuleId = scoringRuleId;
        this.formulaParameters = formulaParameters;
    }
}
