package com.fianceapp.api.scoringconfiguration.presentation.dto;

import com.fianceapp.api.scoringconfiguration.domain.model.IndicatorValueType;
import com.fianceapp.api.scoringconfiguration.domain.model.MeasurementRole;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateIndicatorHttpRequest {
    // Không gửi hoặc gửi null thì giữ nguyên; domain kiểm tra giá trị sau khi ghép dữ liệu.
    private String code;
    private String name;
    private String unit;
    private IndicatorValueType valueType;
    private MeasurementRole measurementRole;
    private String description;
}
