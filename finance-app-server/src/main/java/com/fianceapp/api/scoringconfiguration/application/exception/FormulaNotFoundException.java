package com.fianceapp.api.scoringconfiguration.application.exception;

public class FormulaNotFoundException extends RuntimeException {
    public FormulaNotFoundException(Long id) {
        super("Không tìm thấy công thức có ID: " + id);
    }
}
