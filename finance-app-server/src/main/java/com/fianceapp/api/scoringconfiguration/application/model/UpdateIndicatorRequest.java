package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.IndicatorValueType;
import com.fianceapp.api.scoringconfiguration.domain.model.MeasurementRole;
import lombok.Getter;

@Getter
public class UpdateIndicatorRequest {
    private final Long criterionId;
    private final Long indicatorId;
    private final String code;
    private final String name;
    private final String unit;
    private final IndicatorValueType valueType;
    private final MeasurementRole measurementRole;
    private final String description;

    public UpdateIndicatorRequest(Long criterionId, Long indicatorId, String code, String name, String unit,
                                  IndicatorValueType valueType, MeasurementRole measurementRole,
                                  String description) {
        this.criterionId = criterionId;
        this.indicatorId = indicatorId;
        this.code = code;
        this.name = name;
        this.unit = unit;
        this.valueType = valueType;
        this.measurementRole = measurementRole;
        this.description = description;
    }
}
