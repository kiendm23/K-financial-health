package com.fianceapp.api.scoringconfiguration.domain.model;

import com.fianceapp.api.common.formula.FormulaExpressionContract;
import lombok.Getter;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
public final class Formula {
    private final Long id;
    private final String code;
    private final Integer version;
    private final String expression;
    private final String implementationKey;
    private final Map<String, Object> inputSchema;
    private final String description;

    public Formula(String code, Integer version, String expression, String implementationKey,
                   Map<String, Object> inputSchema, String description) {
        this(null, code, version, expression, implementationKey, inputSchema, description);
    }

    public Formula(Long id, String code, Integer version, String expression, String implementationKey,
                   Map<String, Object> inputSchema, String description) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID công thức phải lớn hơn 0");
        }
        if (version == null || version < 1) {
            throw new IllegalArgumentException("Phiên bản công thức phải lớn hơn hoặc bằng 1");
        }
        this.id = id;
        this.code = requireText(code, "Mã công thức", 100);
        this.version = version;
        this.expression = requireText(expression, "Biểu thức công thức", null);
        this.implementationKey = requireText(implementationKey, "Mã xử lý công thức", 100);
        FormulaImplementationKey.requireKnown(this.implementationKey);
        this.inputSchema = copyInputSchema(inputSchema);
        FormulaExpressionContract.validate(this.expression, this.inputSchema);
        this.description = description;
    }

    private static String requireText(String value, String fieldName, Integer maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " không được để trống");
        }
        if (maxLength != null && value.codePointCount(0, value.length()) > maxLength) {
            throw new IllegalArgumentException(fieldName + " không được vượt quá " + maxLength + " ký tự");
        }
        return value;
    }

    private static Map<String, Object> copyInputSchema(Map<String, Object> schema) {
        if (schema == null || !"object".equals(schema.get("type"))) {
            throw new IllegalArgumentException("inputSchema phải mô tả đầu vào có type là object");
        }
        if (!(schema.get("properties") instanceof Map<?, ?> properties)) {
            throw new IllegalArgumentException("inputSchema.properties phải là một JSON object");
        }
        for (var property : properties.entrySet()) {
            if (!(property.getKey() instanceof String name) || name.isBlank()
                    || !(property.getValue() instanceof Map<?, ?>)) {
                throw new IllegalArgumentException("Mỗi trường trong inputSchema.properties phải có tên và schema dạng object");
            }
        }
        if (schema.containsKey("required")) {
            if (!(schema.get("required") instanceof List<?> required)) {
                throw new IllegalArgumentException("inputSchema.required phải là danh sách tên trường");
            }
            var names = new HashSet<String>();
            for (Object field : required) {
                if (!(field instanceof String name) || !properties.containsKey(name) || !names.add(name)) {
                    throw new IllegalArgumentException("Các trường required phải có trong properties và không được trùng nhau");
                }
            }
        }
        return copyJsonObject(schema);
    }

    private static Map<String, Object> copyJsonObject(Map<?, ?> source) {
        Map<String, Object> copy = new LinkedHashMap<>();
        for (var entry : source.entrySet()) {
            if (!(entry.getKey() instanceof String key)) {
                throw new IllegalArgumentException("Tên thuộc tính JSON phải là chuỗi");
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
            return list.stream().map(Formula::copyJsonValue).toList();
        }
        if (value instanceof Double doubleValue && !Double.isFinite(doubleValue)
                || value instanceof Float floatValue && !Float.isFinite(floatValue)) {
            throw new IllegalArgumentException("Giá trị số trong JSON phải hữu hạn");
        }
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        throw new IllegalArgumentException("inputSchema chứa giá trị không thuộc kiểu dữ liệu JSON");
    }
}
