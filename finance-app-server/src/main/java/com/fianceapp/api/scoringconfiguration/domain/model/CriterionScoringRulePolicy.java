package com.fianceapp.api.scoringconfiguration.domain.model;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Hợp đồng tạo điểm C1–C4 theo tài liệu nghiên cứu, khác với trọng số AHP. */
public final class CriterionScoringRulePolicy {
    private CriterionScoringRulePolicy() {
    }

    public static void requireCompatible(Criterion criterion, ScoringRule rule) {
        if (criterion == null || rule == null) {
            throw new IllegalArgumentException("Tiêu chí và quy tắc chấm điểm không được null");
        }
        ScoringRuleImplementationKey.requireCompatible(rule.getRuleType(), rule.getImplementationKey());
        String code = criterion.getCode().strip().toUpperCase(Locale.ROOT);
        switch (code) {
            case "C1" -> requireC1(rule);
            case "C2" -> requireSingle(rule, "RM", code);
            case "C3" -> requireSingle(rule, "OTR", code);
            case "C4" -> requireSingle(rule, "CVI", code);
            default -> throw new IllegalArgumentException("Chưa khai báo hợp đồng quy tắc tạo điểm cho tiêu chí " + code
                    + "; hiện chỉ hỗ trợ C1, C2, C3, C4 theo nghiên cứu");
        }
    }

    private static void requireC1(ScoringRule rule) {
        if (rule.getRuleType() != ScoringRuleType.WEIGHTED_MEAN
                || !ScoringRuleImplementationKey.WEIGHTED_MEAN_V1.name().equals(rule.getImplementationKey())) {
            throw new IllegalArgumentException("C1 yêu cầu WEIGHTED_MEAN_V1 kết hợp điểm SR và DR theo tỷ lệ 50/50");
        }
        if (!(rule.getParameters().get("weights") instanceof Map<?, ?> weights)
                || !weights.keySet().equals(Set.of("SR", "DR"))
                || !isHalf(weights.get("SR")) || !isHalf(weights.get("DR"))) {
            throw new IllegalArgumentException("C1 yêu cầu parameters.weights gồm đúng SR=0.5 và DR=0.5 theo nghiên cứu");
        }
    }

    private static boolean isHalf(Object value) {
        return value instanceof BigDecimal number && number.compareTo(new BigDecimal("0.5")) == 0;
    }

    private static void requireSingle(ScoringRule rule, String indicatorCode, String criterionCode) {
        if (rule.getRuleType() != ScoringRuleType.SINGLE_INDICATOR
                || !ScoringRuleImplementationKey.SINGLE_INDICATOR_SCORE_V1.name().equals(rule.getImplementationKey())
                || !indicatorCode.equals(rule.getParameters().get("indicatorCode"))) {
            throw new IllegalArgumentException(criterionCode + " yêu cầu SINGLE_INDICATOR_SCORE_V1 lấy điểm "
                    + indicatorCode + " đã quy đổi");
        }
    }
}
