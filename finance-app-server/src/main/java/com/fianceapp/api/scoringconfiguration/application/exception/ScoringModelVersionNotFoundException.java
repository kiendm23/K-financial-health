package com.fianceapp.api.scoringconfiguration.application.exception;

public class ScoringModelVersionNotFoundException extends RuntimeException {
    public ScoringModelVersionNotFoundException(Long id) {
        super("Không tìm thấy phiên bản mô hình có ID: " + id);
    }
}
