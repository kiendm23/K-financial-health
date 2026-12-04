package com.fianceapp.api.scoringconfiguration.domain.model;

import java.util.Arrays;

/** Danh mục cấu hình được hỗ trợ; bộ thực thi được nối vào luồng đánh giá sau. */
public enum ScoringRuleImplementationKey {
    LINEAR_INTERPOLATION_V1(ScoringRuleType.LINEAR_INTERPOLATION),
    WEIGHTED_MEAN_V1(ScoringRuleType.WEIGHTED_MEAN),
    SINGLE_INDICATOR_SCORE_V1(ScoringRuleType.SINGLE_INDICATOR);

    private final ScoringRuleType ruleType;

    ScoringRuleImplementationKey(ScoringRuleType ruleType) {
        this.ruleType = ruleType;
    }

    public static void requireCompatible(ScoringRuleType ruleType, String key) {
        ScoringRuleImplementationKey implementation = Arrays.stream(values())
                .filter(value -> value.name().equals(key))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Mã xử lý quy tắc chưa được khai báo: " + key));
        if (implementation.ruleType != ruleType) {
            throw new IllegalArgumentException("Mã xử lý " + key + " không phù hợp với loại quy tắc " + ruleType);
        }
    }

    public static void requireCompatible(Indicator indicator, ScoringRule rule) {
        if (indicator == null || rule == null) {
            throw new IllegalArgumentException("Đặc trưng và quy tắc chấm điểm không được null");
        }
        requireCompatible(rule.getRuleType(), rule.getImplementationKey());
        if (rule.getRuleType() != ScoringRuleType.LINEAR_INTERPOLATION) {
            throw new IllegalArgumentException("Cấu hình đặc trưng hiện chỉ hỗ trợ quy tắc nội suy tuyến tính");
        }
        if (indicator.getValueType() != IndicatorValueType.NUMERIC) {
            throw new IllegalArgumentException("Quy tắc nội suy yêu cầu đặc trưng kiểu NUMERIC");
        }
    }
}
