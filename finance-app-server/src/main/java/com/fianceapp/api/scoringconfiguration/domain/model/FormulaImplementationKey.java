package com.fianceapp.api.scoringconfiguration.domain.model;

import java.util.Arrays;

/** Danh mục khóa cấu hình; bộ thực thi sẽ được nối vào luồng đánh giá. */
public enum FormulaImplementationKey {
    SAVING_RATE_V1,
    DEFICIT_MONTH_RATE_V1,
    RESERVE_MONTHS_V1,
    ON_TIME_PAYMENT_RATE_V1,
    INCOME_VARIATION_COEFFICIENT_V1;

    public static void requireKnown(String key) {
        if (Arrays.stream(values()).noneMatch(value -> value.name().equals(key))) {
            throw new IllegalArgumentException("Mã xử lý công thức chưa được khai báo: " + key);
        }
    }
}
