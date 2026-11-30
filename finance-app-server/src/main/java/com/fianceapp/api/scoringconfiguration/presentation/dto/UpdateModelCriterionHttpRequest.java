package com.fianceapp.api.scoringconfiguration.presentation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class UpdateModelCriterionHttpRequest {
    private BigDecimal weight;

    @JsonIgnore
    private boolean weightProvided;

    @JsonSetter("weight")
    public void setWeight(BigDecimal weight) {
        this.weight = weight;
        this.weightProvided = true;
    }
}
