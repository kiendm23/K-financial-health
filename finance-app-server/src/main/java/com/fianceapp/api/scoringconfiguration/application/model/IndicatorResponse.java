package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.IndicatorValueType;
import com.fianceapp.api.scoringconfiguration.domain.model.MeasurementRole;
import lombok.Getter;

@Getter
public class IndicatorResponse {
    private final Long id;
    private final Long criterionId;
    private final String code;
    private final String name;
    private final String unit;
    private final IndicatorValueType valueType;
    private final MeasurementRole measurementRole;
    private final String description;

    public IndicatorResponse(Long id, Long criterionId, String code, String name, String unit,
                             IndicatorValueType valueType, MeasurementRole measurementRole,
                             String description) {
        this.id = id;
        this.criterionId = criterionId;
        this.code = code;
        this.name = name;
        this.unit = unit;
        this.valueType = valueType;
        this.measurementRole = measurementRole;
        this.description = description;
    }
}
