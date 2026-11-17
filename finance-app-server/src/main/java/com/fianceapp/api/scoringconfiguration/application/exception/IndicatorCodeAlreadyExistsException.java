package com.fianceapp.api.scoringconfiguration.application.exception;

public class IndicatorCodeAlreadyExistsException extends RuntimeException {
    public IndicatorCodeAlreadyExistsException(String code) {
        super("Mã đặc trưng đã tồn tại: " + code);
    }
}
