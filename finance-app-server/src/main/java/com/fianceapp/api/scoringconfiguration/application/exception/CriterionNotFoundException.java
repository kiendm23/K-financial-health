package com.fianceapp.api.scoringconfiguration.application.exception;

public class CriterionNotFoundException extends RuntimeException {
    public CriterionNotFoundException(Long criterionId) {
        super("Không tìm thấy tiêu chí có ID: " + criterionId);
    }
}
