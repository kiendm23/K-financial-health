package com.fianceapp.api.scoringconfiguration.application.exception;

public class CriterionInactiveException extends RuntimeException {
    public CriterionInactiveException(Long criterionId) {
        super("Tiêu chí có ID: " + criterionId + " đang INACTIVE nên không được chọn cho cấu hình mới");
    }
}
