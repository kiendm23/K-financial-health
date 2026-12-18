package com.fianceapp.api.financialassessment.application.exception;

public class AssessmentInputsChangedException extends RuntimeException {
    public AssessmentInputsChangedException() {
        super("Số liệu đã thay đổi. Vui lòng tải lại dữ liệu trước khi xác nhận.");
    }
}
