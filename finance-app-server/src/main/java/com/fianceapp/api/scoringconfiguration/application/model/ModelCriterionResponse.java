package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.ModelCriterion;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class ModelCriterionResponse {
    private final Long id;
    private final Long modelVersionId;
    private final Long criterionId;
    private final String criterionCode;
    private final String criterionName;
    private final ActivationStatus criterionStatus;
    private final BigDecimal weight;
    private final Long scoringRuleId;

    private ModelCriterionResponse(ModelCriterion configuration) {
        this.id = configuration.getId();
        this.modelVersionId = configuration.getModelVersionId();
        this.criterionId = configuration.getCriterionId();
        this.criterionCode = configuration.getCriterion().getCode();
        this.criterionName = configuration.getCriterion().getName();
        this.criterionStatus = configuration.getCriterion().getStatus();
        this.weight = configuration.getWeight();
        this.scoringRuleId = configuration.getScoringRuleId();
    }

    public static ModelCriterionResponse from(ModelCriterion configuration) {
        return new ModelCriterionResponse(configuration);
    }
}
