package com.fianceapp.api.scoringconfiguration.domain.model;

import java.util.Arrays;

/** Identifies the compatible indicator; arithmetic formulas opt in through their input schema. */
public enum FormulaImplementationKey {
    SAVING_RATE_V1("SR", "PERCENT"),
    DEFICIT_MONTH_RATE_V1("DR", "PERCENT"),
    RESERVE_MONTHS_V1("RM", "MONTH"),
    ON_TIME_PAYMENT_RATE_V1("OTR", "PERCENT"),
    INCOME_VARIATION_COEFFICIENT_V1("CVI", "PERCENT");

    private final String indicatorCode;
    private final String outputUnit;

    FormulaImplementationKey(String indicatorCode, String outputUnit) {
        this.indicatorCode = indicatorCode;
        this.outputUnit = outputUnit;
    }

    public static void requireKnown(String key) {
        if (Arrays.stream(values()).noneMatch(value -> value.name().equals(key))) {
            throw new IllegalArgumentException("Mã xử lý công thức chưa được khai báo: " + key);
        }
    }

    public static void requireCompatible(Indicator indicator, String key) {
        requireKnown(key);
        FormulaImplementationKey implementation = valueOf(key);
        if (!implementation.indicatorCode.equalsIgnoreCase(indicator.getCode().trim())) {
            throw new IllegalArgumentException("Bộ xử lý " + key + " chỉ áp dụng cho đặc trưng "
                    + implementation.indicatorCode + ", không áp dụng cho " + indicator.getCode());
        }
        if (indicator.getValueType() != IndicatorValueType.NUMERIC) {
            throw new IllegalArgumentException("Bộ xử lý " + key + " yêu cầu đặc trưng kiểu NUMERIC");
        }
        String unit = indicator.getUnit().trim();
        boolean percentAlias = "PERCENT".equals(implementation.outputUnit) && "%".equals(unit);
        if (!implementation.outputUnit.equalsIgnoreCase(unit) && !percentAlias) {
            throw new IllegalArgumentException("Bộ xử lý " + key + " yêu cầu đơn vị " + implementation.outputUnit);
        }
    }
}
