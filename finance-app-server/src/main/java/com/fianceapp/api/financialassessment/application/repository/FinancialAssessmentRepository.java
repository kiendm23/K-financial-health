package com.fianceapp.api.financialassessment.application.repository;

import com.fianceapp.api.financialassessment.application.model.AssessmentPage;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;

import java.util.Optional;

public interface FinancialAssessmentRepository {
    FinancialAssessment save(FinancialAssessment assessment);

    AssessmentPage findByUserId(Long userId, AssessmentStatus status, int page, int size);

    Optional<FinancialAssessment> findByIdAndUserId(Long assessmentId, Long userId);

    Optional<FinancialAssessment> findCapturedByIdAndUserId(Long assessmentId, Long userId);

    Optional<FinancialAssessment> findByIdAndUserIdForUpdate(Long assessmentId, Long userId);
}
