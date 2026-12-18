package com.fianceapp.api.financialassessment.application.exception;

public class AssessmentNotFoundException extends RuntimeException {
    public AssessmentNotFoundException() {
        super("Không tìm thấy kỳ đánh giá.");
    }
}
