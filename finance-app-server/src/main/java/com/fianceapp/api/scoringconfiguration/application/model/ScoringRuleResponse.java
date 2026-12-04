package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRule;
import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRuleType;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class ScoringRuleResponse {
    private final Long id;
    private final String code;
    private final Integer version;
    private final ScoringRuleType ruleType;
    private final String implementationKey;
    private final Map<String, Object> parameters;
    private final String description;
    private final List<ScoringRulePointResponse> points;

    private ScoringRuleResponse(ScoringRule rule) {
        this.id = rule.getId();
        this.code = rule.getCode();
        this.version = rule.getVersion();
        this.ruleType = rule.getRuleType();
        this.implementationKey = rule.getImplementationKey();
        this.parameters = rule.getParameters();
        this.description = rule.getDescription();
        this.points = rule.getPoints().stream().map(ScoringRulePointResponse::from).toList();
    }

    public static ScoringRuleResponse from(ScoringRule rule) {
        return new ScoringRuleResponse(rule);
    }
}
