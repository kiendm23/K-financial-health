package com.fianceapp.api.assessmentscoring.application.repository;

import com.fianceapp.api.assessmentscoring.application.model.AssessmentScoringResult.CriterionResult;
import com.fianceapp.api.assessmentscoring.domain.model.AssessmentScore;

import java.time.LocalDateTime;
import java.util.List;

public interface AssessmentScoreRepository {
    void save(AssessmentScore score, LocalDateTime calculatedAt);

    List<CriterionResult> findByAssessmentId(long assessmentId);
}
