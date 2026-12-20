package com.fianceapp.api.assessmentscoring.application.gateway;

import com.fianceapp.api.assessmentscoring.domain.model.ScoringInputs;

public interface AssessmentSnapshotGateway {
    ScoringInputs getCapturedInputs(Long userId, Long assessmentId);
}
