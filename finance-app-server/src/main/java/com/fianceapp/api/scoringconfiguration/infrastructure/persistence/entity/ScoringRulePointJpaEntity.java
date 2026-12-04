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
@Table(name = "scoring_rule_points", uniqueConstraints =
        @UniqueConstraint(name = "uk_scoring_rule_input", columnNames = {"scoring_rule_id", "input_value"}))
public class ScoringRulePointJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scoring_rule_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rule_point_rule"))
    private ScoringRuleJpaEntity rule;

    @Column(name = "input_value", nullable = false, precision = 30, scale = 10)
    private BigDecimal inputValue;

    @Column(name = "score_value", nullable = false, precision = 7, scale = 4)
    private BigDecimal scoreValue;

    protected ScoringRulePointJpaEntity() {
    }

    ScoringRulePointJpaEntity(ScoringRuleJpaEntity rule, BigDecimal inputValue, BigDecimal scoreValue) {
        this.rule = rule;
        this.inputValue = inputValue;
        this.scoreValue = scoreValue;
    }
}
