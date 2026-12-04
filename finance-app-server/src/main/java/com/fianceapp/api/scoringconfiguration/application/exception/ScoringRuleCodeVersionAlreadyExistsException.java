package com.fianceapp.api.scoringconfiguration.application.exception;

public class ScoringRuleCodeVersionAlreadyExistsException extends RuntimeException {
    public ScoringRuleCodeVersionAlreadyExistsException(String code, Integer version) {
        super("Quy tắc đã tồn tại với mã " + code + " và phiên bản " + version);
    }
}
