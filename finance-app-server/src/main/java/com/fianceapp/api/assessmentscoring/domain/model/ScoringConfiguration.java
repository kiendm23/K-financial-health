package com.fianceapp.api.assessmentscoring.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ScoringConfiguration(long modelVersionId, List<Criterion> criteria) {
    public ScoringConfiguration {
        criteria = List.copyOf(criteria);
    }

    public record Criterion(long modelCriterionId, String code, BigDecimal weight, Rule scoringRule,
                            List<Indicator> indicators) {
        public Criterion {
            indicators = List.copyOf(indicators);
        }
    }

    public record Indicator(long modelIndicatorId, String code, String unit, long formulaId, int formulaVersion,
                            String formulaImplementationKey, Rule scoringRule,
                            String formulaExpression, boolean arithmeticExpression) {
        public Indicator(long modelIndicatorId, String code, String unit, long formulaId, int formulaVersion,
                         String formulaImplementationKey, Rule scoringRule) {
            this(modelIndicatorId, code, unit, formulaId, formulaVersion, formulaImplementationKey, scoringRule, null, false);
        }
    }

    public record Rule(long scoringRuleId, int version, String ruleType, String implementationKey, List<Point> points,
                       Map<String, BigDecimal> indicatorWeights, String indicatorCode) {
        public Rule {
            points = List.copyOf(points);
            indicatorWeights = Map.copyOf(indicatorWeights);
        }
    }

    public record Point(BigDecimal inputValue, BigDecimal scoreValue) {
    }
}
