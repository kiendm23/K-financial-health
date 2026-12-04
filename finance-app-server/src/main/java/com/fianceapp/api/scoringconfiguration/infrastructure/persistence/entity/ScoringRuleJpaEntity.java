package com.fianceapp.api.scoringconfiguration.infrastructure.persistence.entity;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRuleType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Getter
@Entity
@Table(name = "scoring_rules", uniqueConstraints =
        @UniqueConstraint(name = "uk_scoring_rule_code_version", columnNames = {"code", "version"}))
public class ScoringRuleJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 100)
    private String code;

    @Column(name = "version", nullable = false, columnDefinition = "INT UNSIGNED")
    private Integer version;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "rule_type", nullable = false, length = 40)
    private ScoringRuleType ruleType;

    @Column(name = "implementation_key", nullable = false, length = 100)
    private String implementationKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parameters", columnDefinition = "JSON")
    private Map<String, Object> parameters;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "rule", cascade = CascadeType.PERSIST)
    @OrderBy("inputValue ASC")
    private List<ScoringRulePointJpaEntity> points = new ArrayList<>();

    protected ScoringRuleJpaEntity() {
    }

    public ScoringRuleJpaEntity(String code, Integer version, ScoringRuleType ruleType, String implementationKey,
                                Map<String, Object> parameters, String description) {
        this.code = code;
        this.version = version;
        this.ruleType = ruleType;
        this.implementationKey = implementationKey;
        this.parameters = parameters;
        this.description = description;
    }

    public void addPoint(BigDecimal inputValue, BigDecimal scoreValue) {
        ScoringRulePointJpaEntity point = new ScoringRulePointJpaEntity(this, inputValue, scoreValue);
        // Hibernate enhancement có thể đã đồng bộ phía inverse khi gán point.rule.
        if (!points.contains(point)) {
            points.add(point);
        }
    }

    public List<ScoringRulePointJpaEntity> getPoints() {
        return Collections.unmodifiableList(points);
    }
}
