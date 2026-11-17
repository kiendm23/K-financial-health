package com.fianceapp.api.scoringconfiguration.presentation.dto;

import com.fianceapp.api.scoringconfiguration.domain.model.IndicatorValueType;
import com.fianceapp.api.scoringconfiguration.domain.model.MeasurementRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateIndicatorHttpRequest {
    // Domain Indicator kiểm tra độ dài theo Unicode code point.
    @NotBlank(message = "Mã đặc trưng không được để trống")
    private String code;

    @NotBlank(message = "Tên đặc trưng không được để trống")
    private String name;

    @NotBlank(message = "Đơn vị không được để trống")
    private String unit;

    @NotNull(message = "Kiểu giá trị không được để trống")
    private IndicatorValueType valueType;

    @NotNull(message = "Vai trò đo lường không được để trống")
    private MeasurementRole measurementRole;

    private String description;
}
