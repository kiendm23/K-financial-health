package com.fianceapp.api.scoringconfiguration.domain.model;

import lombok.Getter;

import java.util.Objects;

@Getter
public final class Indicator {

    private final Long id;
    private final Long criterionId;
    private final String code;
    private final String name;
    private final String unit;
    private final IndicatorValueType valueType;
    private final MeasurementRole measurementRole;
    private final String description;

    public Indicator(
            Long criterionId,
            String code,
            String name,
            String unit,
            IndicatorValueType valueType,
            MeasurementRole measurementRole,
            String description
    ) {
        this(null, criterionId, code, name, unit, valueType, measurementRole, description);
    }

    // Khôi phục đặc trưng đã lưu từ dữ liệu của repository.
    public Indicator(
            Long id,
            Long criterionId,
            String code,
            String name,
            String unit,
            IndicatorValueType valueType,
            MeasurementRole measurementRole,
            String description
    ) {
        if (criterionId == null || criterionId <= 0) {
            throw new IllegalArgumentException("ID tiêu chí phải lớn hơn 0");
        }

        this.id = id;
        this.criterionId = criterionId;
        this.code = requireText(code, "Mã đặc trưng", 50);
        this.name = requireText(name, "Tên đặc trưng", 255);
        this.unit = requireText(unit, "Đơn vị", 30);
        this.valueType = Objects.requireNonNull(valueType, "Kiểu giá trị không được để trống");
        this.measurementRole = Objects.requireNonNull(measurementRole, "Vai trò đo lường không được để trống");
        this.description = description; // Có thể null.
    }

    private static String requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " không được để trống");
        }
        if (value.codePointCount(0, value.length()) > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " không được vượt quá " + maxLength + " ký tự"
            );
        }
        return value;
    }
}