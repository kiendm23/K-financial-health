package com.fianceapp.api.scoringconfiguration.application.exception;

public class ScoringRuleNotFoundException extends RuntimeException {
    public ScoringRuleNotFoundException(Long id) {
        super("Không tìm thấy quy tắc chấm điểm có ID: " + id);
    }
}
