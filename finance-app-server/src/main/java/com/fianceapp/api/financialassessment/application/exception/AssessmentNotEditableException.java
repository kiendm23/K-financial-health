package com.fianceapp.api.financialassessment.application.exception;

public class AssessmentNotEditableException extends RuntimeException {
    public AssessmentNotEditableException() {
        super("Kỳ đánh giá này không còn cho phép chỉnh sửa dữ liệu đầu vào.");
    }
}
