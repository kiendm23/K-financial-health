package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class UpdateModelCriterionRequest {
    private final Long modelVersionId;
    private final Long modelCriterionId;
    private final BigDecimal weight;

    public UpdateModelCriterionRequest(Long modelVersionId, Long modelCriterionId, BigDecimal weight) {
        this.modelVersionId = modelVersionId;
        this.modelCriterionId = modelCriterionId;
        this.weight = weight;
    }
}
