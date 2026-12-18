package com.fianceapp.api.financialassessment.application.usecase;

import com.fianceapp.api.financialassessment.application.model.AssessmentPageResponse;
import com.fianceapp.api.financialassessment.application.model.AssessmentResponse;
import com.fianceapp.api.financialassessment.application.model.CreateAssessmentRequest;
import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;

public interface FinancialAssessmentUseCase {
    AssessmentResponse create(CreateAssessmentRequest request);

    AssessmentPageResponse getAssessments(Long userId, AssessmentStatus status, int page, int size);

    AssessmentResponse getById(Long userId, Long assessmentId);
}
