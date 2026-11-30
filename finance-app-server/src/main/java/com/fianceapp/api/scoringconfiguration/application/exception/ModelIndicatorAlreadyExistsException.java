package com.fianceapp.api.scoringconfiguration.application.exception;

public class ModelIndicatorAlreadyExistsException extends RuntimeException {
    public ModelIndicatorAlreadyExistsException(Long modelCriterionId, Long indicatorId) {
        super("Đặc trưng có ID: " + indicatorId + " đã được chọn trong cấu hình tiêu chí có ID: " + modelCriterionId);
    }
}
