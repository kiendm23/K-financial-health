package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class UpdateModelCriterionRequest {
    private final Long modelVersionId;
    private final Long modelCriterionId;
    private final BigDecimal weight;
    private final boolean weightProvided;
    private final Long scoringRuleId;
    private final boolean scoringRuleIdProvided;

    public UpdateModelCriterionRequest(Long modelVersionId, Long modelCriterionId, BigDecimal weight,
                                       boolean weightProvided, Long scoringRuleId, boolean scoringRuleIdProvided) {
        this.modelVersionId = modelVersionId;
        this.modelCriterionId = modelCriterionId;
        this.weight = weight;
        this.weightProvided = weightProvided;
        this.scoringRuleId = scoringRuleId;
        this.scoringRuleIdProvided = scoringRuleIdProvided;
    }
}
