package com.fianceapp.api.scoringconfiguration.application.model;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class CreateScoringRulePointRequest {
    private final BigDecimal inputValue;
    private final BigDecimal scoreValue;

    public CreateScoringRulePointRequest(BigDecimal inputValue, BigDecimal scoreValue) {
        this.inputValue = inputValue;
        this.scoreValue = scoreValue;
    }
}
