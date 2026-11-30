package com.fianceapp.api.scoringconfiguration.application.exception;

public class ModelCriterionAlreadyExistsException extends RuntimeException {
    public ModelCriterionAlreadyExistsException(Long modelVersionId, Long criterionId) {
        super("Tiêu chí có ID: " + criterionId + " đã được chọn trong phiên bản mô hình có ID: " + modelVersionId);
    }
}
