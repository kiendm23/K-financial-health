package com.fianceapp.api.scoringconfiguration.application.model;

import com.fianceapp.api.scoringconfiguration.domain.model.ConfigurationValidationError;

import java.math.BigDecimal;
import java.util.List;

public record ScoringModelVersionValidationResponse(Long modelVersionId, boolean valid, BigDecimal totalWeight,
                                                    ScoringModelConfigurationResponse configuration,
                                                    List<ConfigurationValidationError> errors) {
    public ScoringModelVersionValidationResponse {
        errors = List.copyOf(errors);
    }
}
