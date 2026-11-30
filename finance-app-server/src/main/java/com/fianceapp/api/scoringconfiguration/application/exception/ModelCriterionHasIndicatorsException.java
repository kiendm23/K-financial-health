package com.fianceapp.api.scoringconfiguration.application.exception;

public class ModelCriterionHasIndicatorsException extends RuntimeException {
    public ModelCriterionHasIndicatorsException(Long modelCriterionId) {
        super("Cấu hình tiêu chí có ID: " + modelCriterionId
                + " đã có cấu hình đặc trưng; cần gỡ cấu hình đặc trưng trước");
    }
}
