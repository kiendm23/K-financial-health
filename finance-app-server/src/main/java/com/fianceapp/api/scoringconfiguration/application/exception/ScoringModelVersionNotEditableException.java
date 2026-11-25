package com.fianceapp.api.scoringconfiguration.application.exception;

public class ScoringModelVersionNotEditableException extends RuntimeException {
    public ScoringModelVersionNotEditableException(Long id) {
        super("Chỉ được sửa phiên bản mô hình ở trạng thái DRAFT. ID phiên bản: " + id);
    }
}
