package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

import java.util.Map;

@Getter
public class UpdateModelIndicatorRequest {
    private final Long modelVersionId;
    private final Long modelCriterionId;
    private final Long modelIndicatorId;
    private final Long formulaId;
    private final boolean formulaIdProvided;
    private final Map<String, Object> formulaParameters;
    private final boolean formulaParametersProvided;

    public UpdateModelIndicatorRequest(Long modelVersionId, Long modelCriterionId, Long modelIndicatorId,
                                       Long formulaId, boolean formulaIdProvided,
                                       Map<String, Object> formulaParameters, boolean formulaParametersProvided) {
        this.modelVersionId = modelVersionId;
        this.modelCriterionId = modelCriterionId;
        this.modelIndicatorId = modelIndicatorId;
        this.formulaId = formulaId;
        this.formulaIdProvided = formulaIdProvided;
        this.formulaParameters = formulaParameters;
        this.formulaParametersProvided = formulaParametersProvided;
    }
}
