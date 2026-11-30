package com.fianceapp.api.scoringconfiguration.domain.model;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
public final class ModelIndicator {
    private final Long id;
    private final ModelCriterion modelCriterion;
    private final Indicator indicator;
    private final Formula formula;
    private final Long scoringRuleId;
    private final Map<String, Object> formulaParameters;

    public ModelIndicator(ModelCriterion modelCriterion, Indicator indicator, Formula formula,
                          Map<String, Object> formulaParameters) {
        this(null, modelCriterion, indicator, formula, null, formulaParameters);
    }

    public ModelIndicator(Long id, ModelCriterion modelCriterion, Indicator indicator, Formula formula,
                          Long scoringRuleId, Map<String, Object> formulaParameters) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID cấu hình đặc trưng phải lớn hơn 0");
        }
        if (modelCriterion == null || modelCriterion.getId() == null || modelCriterion.getId() <= 0) {
            throw new IllegalArgumentException("Phải chọn cấu hình tiêu chí đã tồn tại");
        }
        if (indicator == null || indicator.getId() == null || indicator.getId() <= 0) {
            throw new IllegalArgumentException("Phải chọn đặc trưng đã tồn tại");
        }
        if (!modelCriterion.getCriterionId().equals(indicator.getCriterionId())) {
            throw new IllegalArgumentException("Đặc trưng phải thuộc đúng tiêu chí của cấu hình");
        }
        if (formula == null || formula.getId() == null || formula.getId() <= 0) {
            throw new IllegalArgumentException("Phải chọn công thức đã tồn tại");
        }
        if (scoringRuleId != null && scoringRuleId <= 0) {
            throw new IllegalArgumentException("ID quy tắc chấm điểm phải lớn hơn 0");
        }
        this.id = id;
        this.modelCriterion = modelCriterion;
        this.indicator = indicator;
        this.formula = formula;
        this.scoringRuleId = scoringRuleId;
        this.formulaParameters = formulaParameters == null ? null : copyJsonObject(formulaParameters);
    }

    public Long getModelVersionId() {
        return modelCriterion.getModelVersionId();
    }

    public Long getModelCriterionId() {
        return modelCriterion.getId();
    }

    public Long getIndicatorId() {
        return indicator.getId();
    }

    public Long getFormulaId() {
        return formula.getId();
    }

    private static Map<String, Object> copyJsonObject(Map<?, ?> source) {
        Map<String, Object> copy = new LinkedHashMap<>();
        for (var entry : source.entrySet()) {
            if (!(entry.getKey() instanceof String key)) {
                throw new IllegalArgumentException("Tên thuộc tính formulaParameters phải là chuỗi");
            }
            copy.put(key, copyJsonValue(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }

    private static Object copyJsonValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            return copyJsonObject(map);
        }
        if (value instanceof List<?> list) {
            return list.stream().map(ModelIndicator::copyJsonValue).toList();
        }
        if (value instanceof Double doubleValue && !Double.isFinite(doubleValue)
                || value instanceof Float floatValue && !Float.isFinite(floatValue)) {
            throw new IllegalArgumentException("Giá trị số trong formulaParameters phải hữu hạn");
        }
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        throw new IllegalArgumentException("formulaParameters chứa giá trị không thuộc kiểu dữ liệu JSON");
    }
}
