package com.fianceapp.api.financialassessment.application.exception;

public class AssessmentInputsNotCapturedException extends RuntimeException {
    public AssessmentInputsNotCapturedException() {
        super("Kỳ đánh giá chưa chốt dữ liệu đầu vào.");
    }
}
