package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Cây cấu hình đã hợp lệ. Không chứa formulaId, expression, implementation/schema/parameters của công thức. */
public record ScoringModelConfigurationResponse(Long id, String versionCode, String name, String status,
                                                String description, LocalDateTime createdAt, LocalDateTime publishedAt,
                                                List<CriterionNode> criteria) {
    public ScoringModelConfigurationResponse {
        criteria = List.copyOf(criteria);
    }

    public record CriterionNode(Long modelCriterionId, Long criterionId, String code, String name, String status,
                                 String description, BigDecimal weight, RuleNode scoringRule, List<IndicatorNode> indicators) {
        public CriterionNode {
            indicators = List.copyOf(indicators);
        }
    }

    public record IndicatorNode(Long modelIndicatorId, Long indicatorId, String code, String name, String unit,
                                 String valueType, String measurementRole, String description, RuleNode scoringRule) { }

    public record RuleNode(Long id, String code, Integer version, String ruleType, String implementationKey,
                            Object parameters, String description, List<Point> points) {
        public RuleNode {
            parameters = ScoringModelConfiguration.immutableJson(parameters);
            points = List.copyOf(points);
        }
    }

    public static ScoringModelConfigurationResponse from(ScoringModelConfiguration configuration) {
        Version version = configuration.version();
        List<CriterionNode> criteria = configuration.criteria().stream().map(row -> {
            CriterionDefinition criterion = row.criterion();
            List<IndicatorNode> indicators = row.indicators().stream().map(selected -> {
                IndicatorDefinition indicator = selected.indicator();
                return new IndicatorNode(selected.id(), selected.indicatorId(), indicator.code(), indicator.name(),
                        indicator.unit(), indicator.valueType(), indicator.measurementRole(), indicator.description(),
                        rule(configuration.rules().get(selected.scoringRuleId())));
            }).toList();
            return new CriterionNode(row.id(), row.criterionId(), criterion.code(), criterion.name(), criterion.status(),
                    criterion.description(), row.weight(), rule(configuration.rules().get(row.scoringRuleId())), indicators);
        }).toList();
        return new ScoringModelConfigurationResponse(version.id(), version.versionCode(), version.name(), version.status(),
                version.description(), version.createdAt(), version.publishedAt(), criteria);
    }

    private static RuleNode rule(RuleDefinition rule) {
        return new RuleNode(rule.id(), rule.code(), rule.version(), rule.ruleType(), rule.implementationKey(),
                rule.parameters(), rule.description(), rule.points());
    }
}
