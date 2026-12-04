package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.CreateScoringRuleRequest;
import com.fianceapp.api.scoringconfiguration.application.model.ScoringRuleResponse;

import java.util.List;

public interface ScoringRuleUseCase {
    ScoringRuleResponse create(CreateScoringRuleRequest request);

    List<ScoringRuleResponse> getAll();

    ScoringRuleResponse getById(Long id);
}
