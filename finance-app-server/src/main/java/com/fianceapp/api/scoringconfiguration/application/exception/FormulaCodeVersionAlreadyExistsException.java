package com.fianceapp.api.scoringconfiguration.application.exception;

public class FormulaCodeVersionAlreadyExistsException extends RuntimeException {
    public FormulaCodeVersionAlreadyExistsException(String code, Integer version) {
        super("Công thức đã tồn tại với mã " + code + " và phiên bản " + version);
    }
}
