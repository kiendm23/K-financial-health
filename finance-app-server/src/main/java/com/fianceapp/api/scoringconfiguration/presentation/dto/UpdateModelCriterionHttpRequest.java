package com.fianceapp.api.scoringconfiguration.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class UpdateModelCriterionHttpRequest {
    private BigDecimal weight;
    private Long scoringRuleId;

    @JsonIgnore
    private boolean weightProvided;

    @JsonIgnore
    private boolean scoringRuleIdProvided;

    @JsonSetter("weight")
    public void setWeight(BigDecimal weight) {
        this.weight = weight;
        this.weightProvided = true;
    }

    @JsonSetter("scoringRuleId")
    public void setScoringRuleId(Long scoringRuleId) {
        this.scoringRuleId = scoringRuleId;
        this.scoringRuleIdProvided = true;
    }
}
