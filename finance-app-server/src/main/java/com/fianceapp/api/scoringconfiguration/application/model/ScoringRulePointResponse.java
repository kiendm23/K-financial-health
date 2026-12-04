package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRulePoint;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class ScoringRulePointResponse {
    private final Long id;
    private final BigDecimal inputValue;
    private final BigDecimal scoreValue;

    private ScoringRulePointResponse(ScoringRulePoint point) {
        this.id = point.getId();
        this.inputValue = point.getInputValue();
        this.scoreValue = point.getScoreValue();
    }

    public static ScoringRulePointResponse from(ScoringRulePoint point) {
        return new ScoringRulePointResponse(point);
    }
}
