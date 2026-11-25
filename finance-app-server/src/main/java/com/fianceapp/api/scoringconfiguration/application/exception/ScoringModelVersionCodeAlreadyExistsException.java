package com.fianceapp.api.scoringconfiguration.application.exception;

public class ScoringModelVersionCodeAlreadyExistsException extends RuntimeException {
    public ScoringModelVersionCodeAlreadyExistsException(String versionCode) {
        super("Mã phiên bản mô hình đã tồn tại: " + versionCode);
    }
}
