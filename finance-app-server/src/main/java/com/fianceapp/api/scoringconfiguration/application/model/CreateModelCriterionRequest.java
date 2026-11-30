package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class CreateModelCriterionRequest {
    private final Long modelVersionId;
    private final Long criterionId;
    private final BigDecimal weight;

    public CreateModelCriterionRequest(Long modelVersionId, Long criterionId, BigDecimal weight) {
        this.modelVersionId = modelVersionId;
        this.criterionId = criterionId;
        this.weight = weight;
    }
}
