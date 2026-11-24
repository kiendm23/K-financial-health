package com.fianceapp.api.scoringconfiguration.application.exception;

public class IndicatorCodeAlreadyExistsException extends RuntimeException {
    public IndicatorCodeAlreadyExistsException(Long criterionId, String code) {
        super("Mã đặc trưng " + code + " đã tồn tại trong tiêu chí có ID: " + criterionId);
    }
}
