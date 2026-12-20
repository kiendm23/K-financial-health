package com.fianceapp.api.assessmentscoring.application.exception;

public class ScoringConfigurationUnavailableException extends RuntimeException {
    public ScoringConfigurationUnavailableException(long modelVersionId, String reason) {
        super("Phiên bản mô hình " + modelVersionId + " không thể dùng để chấm điểm. " + reason);
    }
}
