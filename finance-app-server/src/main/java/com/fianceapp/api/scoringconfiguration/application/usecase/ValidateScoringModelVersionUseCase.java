package com.fianceapp.api.scoringconfiguration.application.usecase;

import com.fianceapp.api.scoringconfiguration.application.model.ScoringModelVersionValidationResponse;

public interface ValidateScoringModelVersionUseCase {
    ScoringModelVersionValidationResponse validate(Long modelVersionId);
}
