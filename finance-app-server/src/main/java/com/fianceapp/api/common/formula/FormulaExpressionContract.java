package com.fianceapp.api.common.formula;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class FormulaExpressionContract {
    public static final String LANGUAGE_FIELD = "x-expressionLanguage";
    public static final String LANGUAGE = "ARITHMETIC_V1";
    public static final Set<String> VARIABLES = Set.of(
            "totalIncome", "totalExpense", "totalEssentialExpense", "monthCount", "deficitMonthCount",
            "availableReserveAmount", "averageEssentialExpense", "meanMonthlyIncome", "incomeStandardDeviation",
            "onTimePaidBillCount", "eligibleBillCount", "onTimeFullyPaidBillCount", "dueBillCount");
    private static final Set<String> COUNTS = Set.of("monthCount", "deficitMonthCount", "onTimePaidBillCount",
            "eligibleBillCount", "onTimeFullyPaidBillCount", "dueBillCount");

    private FormulaExpressionContract() {}

    public static boolean enabled(Object rawSchema) {
        return rawSchema instanceof Map<?, ?> schema && LANGUAGE.equals(schema.get(LANGUAGE_FIELD));
    }

    public static void validate(String expression, Map<String, Object> schema) {
        if (!schema.containsKey(LANGUAGE_FIELD)) return; // Existing formulas retain their original execution.
        if (!enabled(schema)) throw new IllegalArgumentException("Ngôn ngữ biểu thức không được hỗ trợ");
        Set<String> used = ArithmeticExpression.parse(expression).variables();
        for (String variable : used) {
            if (!VARIABLES.contains(variable)) throw new IllegalArgumentException("Đầu vào không được hỗ trợ: " + variable);
        }
        Map<?, ?> properties = (Map<?, ?>) schema.get("properties");
        if (!used.equals(properties.keySet())) throw new IllegalArgumentException("Cấu trúc đầu vào phải khớp các dữ liệu được dùng trong biểu thức");
        Object required = schema.get("required");
        if (!(required instanceof java.util.List<?> names) || !new HashSet<>(names).equals(used)) {
            throw new IllegalArgumentException("Các đầu vào được sử dụng phải nằm trong danh sách bắt buộc");
        }
        for (String name : used) {
            Map<?, ?> property = (Map<?, ?>) properties.get(name);
            String type = COUNTS.contains(name) ? "integer" : "number";
            if (!type.equals(property.get("type"))) throw new IllegalArgumentException("Kiểu dữ liệu đầu vào không phù hợp: " + name);
        }
    }
}
