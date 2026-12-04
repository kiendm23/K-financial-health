package com.fianceapp.api.scoringconfiguration.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bản đọc bất biến; giữ giá trị thiếu/sai để validation có thể báo đầy đủ từng trường. */
public record ScoringModelConfiguration(Version version, List<CriterionSelection> criteria,
                                        Map<Long, RuleDefinition> rules) {
    public ScoringModelConfiguration {
        criteria = List.copyOf(criteria);
        rules = Collections.unmodifiableMap(new LinkedHashMap<>(rules));
    }

    public record Version(Long id, String versionCode, String name, String status, String description,
                          LocalDateTime createdAt, LocalDateTime publishedAt) { }

    public record CriterionDefinition(Long id, String code, String name, String status, String description) { }

    public record CriterionSelection(Long id, Long modelVersionId, Long criterionId, CriterionDefinition criterion,
                                     BigDecimal weight, Long scoringRuleId, List<IndicatorSelection> indicators) {
        public CriterionSelection {
            indicators = List.copyOf(indicators);
        }
    }

    public record IndicatorDefinition(Long id, Long criterionId, String code, String name, String unit,
                                      String valueType, String measurementRole, String description) { }

    public record IndicatorSelection(Long id, Long modelCriterionId, Long indicatorId, IndicatorDefinition indicator,
                                     Long formulaId, FormulaDefinition formula, Long scoringRuleId,
                                     Object formulaParameters) {
        public IndicatorSelection {
            formulaParameters = immutableJson(formulaParameters);
        }
    }

    public record FormulaDefinition(Long id, String code, Integer version, String expression,
                                    String implementationKey, Object inputSchema, String description) {
        public FormulaDefinition {
            inputSchema = immutableJson(inputSchema);
        }
    }

    public record RuleDefinition(Long id, String code, Integer version, String ruleType, String implementationKey,
                                 Object parameters, String description, List<Point> points) {
        public RuleDefinition {
            parameters = immutableJson(parameters);
            points = List.copyOf(points);
        }
    }

    public record Point(Long id, BigDecimal inputValue, BigDecimal scoreValue) { }

    public static Object immutableJson(Object value) {
        if (value instanceof Map<?, ?> source) {
            Map<String, Object> copy = new LinkedHashMap<>();
            source.forEach((key, item) -> copy.put(String.valueOf(key), immutableJson(item)));
            return Collections.unmodifiableMap(copy);
        }
        if (value instanceof List<?> source) {
            return source.stream().map(ScoringModelConfiguration::immutableJson).toList();
        }
        return value;
    }
}
