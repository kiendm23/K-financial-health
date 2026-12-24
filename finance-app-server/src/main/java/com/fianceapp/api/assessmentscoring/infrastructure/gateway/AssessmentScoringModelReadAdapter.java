package com.fianceapp.api.assessmentscoring.infrastructure.gateway;

import com.fianceapp.api.common.formula.FormulaExpressionContract;
import com.fianceapp.api.assessmentscoring.application.exception.ScoringConfigurationUnavailableException;
import com.fianceapp.api.assessmentscoring.application.gateway.AssessmentScoringModelGateway;
import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration;
import com.fianceapp.api.scoringconfiguration.application.repository.ScoringModelConfigurationRepository;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration.CriterionSelection;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration.IndicatorSelection;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfiguration.RuleDefinition;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelConfigurationValidator;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringModelVersionStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRuleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
public class AssessmentScoringModelReadAdapter implements AssessmentScoringModelGateway {
    private final ScoringModelConfigurationRepository configurations;

    public AssessmentScoringModelReadAdapter(ScoringModelConfigurationRepository configurations) {
        this.configurations = configurations;
    }

    @Override
    public ScoringConfiguration getConfiguration(long modelVersionId) {
        if (modelVersionId <= 0) {
            throw new IllegalArgumentException("ID phiên bản mô hình phải lớn hơn 0");
        }

        var configuration = configurations.findByVersionId(modelVersionId)
                .orElseThrow(() -> new ScoringConfigurationUnavailableException(modelVersionId,
                        "Không tìm thấy cấu hình."));
        String status = configuration.version().status();
        if (!ScoringModelVersionStatus.PUBLISHED.name().equals(status)
                && !ScoringModelVersionStatus.RETIRED.name().equals(status)) {
            throw new ScoringConfigurationUnavailableException(modelVersionId,
                    "Cần phiên bản đã công bố hoặc đã ngừng sử dụng.");
        }
        if (!ScoringModelConfigurationValidator.validateForScoring(configuration).valid()) {
            throw new ScoringConfigurationUnavailableException(modelVersionId,
                    "Cấu hình thiếu dữ liệu hoặc có quy tắc không hợp lệ.");
        }

        var criteria = configuration.criteria().stream()
                .map(row -> toCriterion(row, configuration.rules()))
                .toList();
        return new ScoringConfiguration(configuration.version().id(), criteria);
    }

    private static ScoringConfiguration.Criterion toCriterion(CriterionSelection row, Map<Long, RuleDefinition> rules) {
        var indicators = row.indicators().stream()
                .map(indicator -> toIndicator(indicator, rules.get(indicator.scoringRuleId())))
                .toList();
        return new ScoringConfiguration.Criterion(row.id(), normalizeCode(row.criterion().code()), row.weight(),
                toRule(rules.get(row.scoringRuleId())), indicators);
    }

    private static ScoringConfiguration.Indicator toIndicator(IndicatorSelection row, RuleDefinition rule) {
        var indicator = row.indicator();
        var formula = row.formula();
        return new ScoringConfiguration.Indicator(row.id(), normalizeCode(indicator.code()), indicator.unit().strip(),
                row.formulaId(), formula.version(), formula.implementationKey(), toRule(rule),
                formula.expression(), FormulaExpressionContract.enabled(formula.inputSchema()));
    }

    private static ScoringConfiguration.Rule toRule(RuleDefinition rule) {
        var points = rule.points().stream()
                .sorted(Comparator.comparing(ScoringModelConfiguration.Point::inputValue))
                .map(point -> new ScoringConfiguration.Point(point.inputValue(), point.scoreValue()))
                .toList();
        var type = ScoringRuleType.valueOf(rule.ruleType());
        Map<String, BigDecimal> weights = Map.of();
        String indicatorCode = null;
        if (type == ScoringRuleType.WEIGHTED_MEAN) {
            weights = readWeights((Map<?, ?>) rule.parameters());
        } else if (type == ScoringRuleType.SINGLE_INDICATOR) {
            var parameters = (Map<?, ?>) rule.parameters();
            indicatorCode = normalizeCode((String) parameters.get("indicatorCode"));
        }

        return new ScoringConfiguration.Rule(rule.id(), rule.version(), rule.ruleType(),
                rule.implementationKey().strip(), points, weights, indicatorCode);
    }

    private static Map<String, BigDecimal> readWeights(Map<?, ?> parameters) {
        var weights = new HashMap<String, BigDecimal>();
        var rawWeights = (Map<?, ?>) parameters.get("weights");
        for (var entry : rawWeights.entrySet()) {
            String code = normalizeCode((String) entry.getKey());
            BigDecimal weight = new BigDecimal(entry.getValue().toString());
            weights.put(code, weight);
        }
        return weights;
    }

    private static String normalizeCode(String code) {
        return code.strip().toUpperCase(Locale.ROOT);
    }
}
