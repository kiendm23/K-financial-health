package com.fianceapp.api.financialassessment.application.model;

import java.util.List;

public record AssessmentValidationResponse(boolean valid, List<InputValidationError> errors) {
    public AssessmentValidationResponse {
        errors = List.copyOf(errors);
    }
}
