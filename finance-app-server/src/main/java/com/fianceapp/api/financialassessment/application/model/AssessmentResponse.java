package com.fianceapp.api.financialassessment.application.model;

import com.fianceapp.api.financialassessment.domain.model.AssessmentStatus;
import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;

import java.time.LocalDate;

public record AssessmentResponse(Long id, LocalDate periodStart, LocalDate periodEnd, AssessmentStatus status) {
    public static AssessmentResponse from(FinancialAssessment assessment) {
        return new AssessmentResponse(assessment.getId(), assessment.getPeriodStart(),
                assessment.getPeriodEnd(), assessment.getStatus());
    }
}
