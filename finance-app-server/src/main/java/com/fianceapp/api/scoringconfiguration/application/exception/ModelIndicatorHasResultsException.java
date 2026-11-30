package com.fianceapp.api.scoringconfiguration.application.exception;

public class ModelIndicatorHasResultsException extends RuntimeException {
    public ModelIndicatorHasResultsException(Long modelIndicatorId) {
        super("Cấu hình đặc trưng có ID: " + modelIndicatorId + " đã được kết quả đánh giá tham chiếu nên không được gỡ");
    }
}
