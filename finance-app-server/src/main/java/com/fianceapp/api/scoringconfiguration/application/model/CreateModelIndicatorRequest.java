package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

import java.util.Map;

@Getter
public class CreateModelIndicatorRequest {
    private final Long modelVersionId;
    private final Long modelCriterionId;
    private final Long indicatorId;
    private final Long formulaId;
    private final Long scoringRuleId;
    private final Map<String, Object> formulaParameters;

    public CreateModelIndicatorRequest(Long modelVersionId, Long modelCriterionId, Long indicatorId,
                                       Long formulaId, Long scoringRuleId, Map<String, Object> formulaParameters) {
        this.modelVersionId = modelVersionId;
        this.modelCriterionId = modelCriterionId;
        this.indicatorId = indicatorId;
        this.formulaId = formulaId;
        this.scoringRuleId = scoringRuleId;
        this.formulaParameters = formulaParameters;
    }
}
