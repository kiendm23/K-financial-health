package com.fianceapp.api.scoringconfiguration.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Getter
public final class ScoringRule {
    private final Long id;
    private final String code;
    private final Integer version;
    private final ScoringRuleType ruleType;
    private final String implementationKey;
    private final Map<String, Object> parameters;
    private final String description;
    private final List<ScoringRulePoint> points;

    public ScoringRule(String code, Integer version, ScoringRuleType ruleType, String implementationKey,
                       Map<String, Object> parameters, String description, List<ScoringRulePoint> points) {
        this(null, code, version, ruleType, implementationKey, parameters, description, points);
    }

    public ScoringRule(Long id, String code, Integer version, ScoringRuleType ruleType, String implementationKey,
                       Map<String, Object> parameters, String description, List<ScoringRulePoint> points) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID quy tắc chấm điểm phải lớn hơn 0");
        }
        if (version == null || version < 1) {
            throw new IllegalArgumentException("Phiên bản quy tắc phải lớn hơn hoặc bằng 1");
        }
        if (ruleType == null) {
            throw new IllegalArgumentException("Loại quy tắc không được null");
        }
        this.id = id;
        this.code = requireText(code, "Mã quy tắc", 100);
        this.version = version;
        this.ruleType = ruleType;
        this.implementationKey = requireText(implementationKey, "Mã xử lý quy tắc", 100);
        ScoringRuleImplementationKey.requireCompatible(ruleType, this.implementationKey);
        this.parameters = validateParameters(ruleType, parameters);
        this.description = description;
        if (ruleType == ScoringRuleType.LINEAR_INTERPOLATION) {
            this.points = validatePoints(points);
        } else {
            if (points != null && !points.isEmpty()) {
                throw new IllegalArgumentException("Quy tắc tạo điểm tiêu chí không sử dụng điểm neo; points phải bỏ qua, null hoặc []");
            }
            this.points = List.of();
        }
    }

    private static String requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " không được để trống");
        }
        String normalized = value.strip();
        if (normalized.codePointCount(0, normalized.length()) > maxLength) {
            throw new IllegalArgumentException(field + " không được vượt quá " + maxLength + " ký tự");
        }
        return normalized;
    }

    private static List<ScoringRulePoint> validatePoints(List<ScoringRulePoint> points) {
        if (points == null || points.size() < 2) {
            throw new IllegalArgumentException("Quy tắc nội suy phải có ít nhất hai điểm neo");
        }
        List<ScoringRulePoint> sorted = new ArrayList<>(points);
        if (sorted.stream().anyMatch(point -> point == null)) {
            throw new IllegalArgumentException("Danh sách điểm neo không được chứa phần tử null");
        }
        sorted.sort(Comparator.comparing(ScoringRulePoint::getInputValue));
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i - 1).getInputValue().compareTo(sorted.get(i).getInputValue()) == 0) {
                throw new IllegalArgumentException("Các điểm neo không được trùng giá trị đầu vào");
            }
        }
        return List.copyOf(sorted);
    }

    private static Map<String, Object> validateParameters(ScoringRuleType type, Map<String, Object> parameters) {
        return switch (type) {
            case LINEAR_INTERPOLATION -> {
                if (parameters != null && !parameters.isEmpty()) {
                    throw new IllegalArgumentException("LINEAR_INTERPOLATION_V1 chỉ nhận parameters là null hoặc {}; "
                            + "các mốc quy đổi phải được khai báo trong points");
                }
                yield parameters == null ? null : Map.of();
            }
            case WEIGHTED_MEAN -> {
                requireParameterKeys(parameters, "weights");
                if (!(parameters.get("weights") instanceof Map<?, ?> rawWeights) || rawWeights.size() < 2) {
                    throw new IllegalArgumentException("parameters.weights phải là object có ít nhất hai mã đặc trưng");
                }
                Map<String, BigDecimal> weights = new LinkedHashMap<>();
                BigDecimal total = BigDecimal.ZERO;
                for (var entry : rawWeights.entrySet()) {
                    if (!(entry.getKey() instanceof String code)) {
                        throw new IllegalArgumentException("Mã đặc trưng trong weights phải là chuỗi");
                    }
                    String normalized = normalizeIndicatorCode(code);
                    BigDecimal weight = requireWeight(entry.getValue());
                    if (weights.putIfAbsent(normalized, weight) != null) {
                        throw new IllegalArgumentException("Mã đặc trưng trong weights không được trùng sau chuẩn hóa: " + normalized);
                    }
                    total = total.add(weight);
                }
                if (total.compareTo(BigDecimal.ONE) != 0) {
                    throw new IllegalArgumentException("Tổng tỷ lệ kết hợp trong parameters.weights phải bằng 1");
                }
                yield Map.of("weights", Collections.unmodifiableMap(weights));
            }
            case SINGLE_INDICATOR -> {
                requireParameterKeys(parameters, "indicatorCode");
                if (!(parameters.get("indicatorCode") instanceof String code)) {
                    throw new IllegalArgumentException("parameters.indicatorCode phải là mã đặc trưng");
                }
                yield Map.of("indicatorCode", normalizeIndicatorCode(code));
            }
        };
    }

    private static void requireParameterKeys(Map<String, Object> parameters, String key) {
        if (parameters == null || !parameters.keySet().equals(Set.of(key))) {
            throw new IllegalArgumentException("parameters phải là object chỉ có thuộc tính " + key);
        }
    }

    private static String normalizeIndicatorCode(String code) {
        String normalized = requireText(code, "Mã đặc trưng trong quy tắc", 50).toUpperCase(Locale.ROOT);
        if (normalized.codePointCount(0, normalized.length()) > 50) {
            throw new IllegalArgumentException("Mã đặc trưng sau chuẩn hóa không được vượt quá 50 ký tự");
        }
        return normalized;
    }

    private static BigDecimal requireWeight(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("Tỷ lệ kết hợp phải là số JSON, không phải chuỗi");
        }
        BigDecimal weight;
        try {
            weight = new BigDecimal(number.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Tỷ lệ kết hợp phải là số hữu hạn", exception);
        }
        if (weight.compareTo(BigDecimal.ZERO) <= 0 || weight.compareTo(BigDecimal.ONE) > 0
                || weight.stripTrailingZeros().scale() > 10) {
            throw new IllegalArgumentException("Tỷ lệ kết hợp phải lớn hơn 0, không vượt quá 1 và có tối đa 10 chữ số thập phân có nghĩa");
        }
        return weight;
    }
}
