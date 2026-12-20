package com.fianceapp.api.assessmentscoring.application.gateway;

import com.fianceapp.api.assessmentscoring.domain.model.ScoringConfiguration;

public interface AssessmentScoringModelGateway {
    ScoringConfiguration getConfiguration(long modelVersionId);
}
