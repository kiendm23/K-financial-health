package com.fianceapp.api.scoringconfiguration.domain.model;

public record ConfigurationValidationError(String code, String message, String path, String field,
                                            Long modelCriterionId, String criterionCode,
                                            Long modelIndicatorId, String indicatorCode,
                                            Object expectedValue, Object actualValue) {
    public ConfigurationValidationError {
        expectedValue = ScoringModelConfiguration.immutableJson(expectedValue);
        actualValue = ScoringModelConfiguration.immutableJson(actualValue);
    }
}
