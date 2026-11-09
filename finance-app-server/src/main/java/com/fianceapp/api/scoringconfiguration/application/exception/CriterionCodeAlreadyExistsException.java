package com.fianceapp.api.scoringconfiguration.application.exception;

public class CriterionCodeAlreadyExistsException extends RuntimeException {

    public CriterionCodeAlreadyExistsException(String code) {
        super("Mã tiêu chí đã tồn tại: " + code);
    }
}