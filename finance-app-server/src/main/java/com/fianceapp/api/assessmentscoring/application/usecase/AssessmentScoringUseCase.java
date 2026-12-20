package com.fianceapp.api.assessmentscoring.application.usecase;

import com.fianceapp.api.assessmentscoring.application.model.AssessmentScoringResult;

public interface AssessmentScoringUseCase {
    AssessmentScoringResult score(Long userId, Long assessmentId);

    AssessmentScoringResult getResult(Long userId, Long assessmentId);
}
