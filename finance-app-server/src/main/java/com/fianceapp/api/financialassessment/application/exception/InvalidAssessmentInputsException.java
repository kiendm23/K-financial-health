package com.fianceapp.api.financialassessment.application.exception;

import com.fianceapp.api.financialassessment.application.model.InputValidationError;

import java.util.List;

public class InvalidAssessmentInputsException extends RuntimeException {
    private final List<InputValidationError> errors;

    public InvalidAssessmentInputsException(List<InputValidationError> errors) {
        super("Dữ liệu đầu vào chưa đủ điều kiện để chốt kỳ đánh giá.");
        this.errors = List.copyOf(errors);
    }

    public List<InputValidationError> getErrors() {
        return errors;
    }
}
