package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ScoringRuleType;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Getter
public class CreateScoringRuleRequest {
    private final String code;
    private final Integer version;
    private final ScoringRuleType ruleType;
    private final String implementationKey;
    private final Map<String, Object> parameters;
    private final String description;
    private final List<CreateScoringRulePointRequest> points;

    public CreateScoringRuleRequest(String code, Integer version, ScoringRuleType ruleType, String implementationKey,
                                    Map<String, Object> parameters, String description,
                                    List<CreateScoringRulePointRequest> points) {
        this.code = code;
        this.version = version;
        this.ruleType = ruleType;
        this.implementationKey = implementationKey;
        this.parameters = parameters;
        this.description = description;
        this.points = points == null ? null : Collections.unmodifiableList(new ArrayList<>(points));
    }
}
