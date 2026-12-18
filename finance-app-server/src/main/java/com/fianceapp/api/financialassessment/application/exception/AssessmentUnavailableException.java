package com.fianceapp.api.financialassessment.application.exception;

public class AssessmentUnavailableException extends RuntimeException {
    public AssessmentUnavailableException() {
        super("Hiện chưa thể tạo kỳ đánh giá. Vui lòng thử lại sau.");
    }
}
