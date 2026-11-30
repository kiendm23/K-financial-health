package com.fianceapp.api.scoringconfiguration.application.exception;

public class ModelIndicatorNotFoundException extends RuntimeException {
    public ModelIndicatorNotFoundException(Long modelCriterionId, Long modelIndicatorId) {
        super("Không tìm thấy cấu hình đặc trưng có ID: " + modelIndicatorId
                + " trong cấu hình tiêu chí có ID: " + modelCriterionId);
    }
}
