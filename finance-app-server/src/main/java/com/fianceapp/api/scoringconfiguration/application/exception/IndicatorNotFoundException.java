package com.fianceapp.api.scoringconfiguration.application.exception;

public class IndicatorNotFoundException extends RuntimeException {
    public IndicatorNotFoundException(Long criterionId, Long indicatorId) {
        super("Không tìm thấy đặc trưng có ID: " + indicatorId
                + " trong tiêu chí có ID: " + criterionId);
    }
}
