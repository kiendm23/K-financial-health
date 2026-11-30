package com.fianceapp.api.scoringconfiguration.application.exception;

public class ModelCriterionNotFoundException extends RuntimeException {
    public ModelCriterionNotFoundException(Long modelVersionId, Long modelCriterionId) {
        super("Không tìm thấy cấu hình tiêu chí có ID: " + modelCriterionId
                + " trong phiên bản mô hình có ID: " + modelVersionId);
    }
}
