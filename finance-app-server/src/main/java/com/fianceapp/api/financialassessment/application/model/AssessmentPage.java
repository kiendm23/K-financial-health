package com.fianceapp.api.financialassessment.application.model;

import com.fianceapp.api.financialassessment.domain.model.FinancialAssessment;

import java.util.List;

public record AssessmentPage(List<FinancialAssessment> items, long totalElements) {
    public AssessmentPage {
        items = List.copyOf(items);
    }
}
