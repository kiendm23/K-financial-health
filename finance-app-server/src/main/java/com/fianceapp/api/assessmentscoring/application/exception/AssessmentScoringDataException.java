package com.fianceapp.api.assessmentscoring.application.exception;

public class AssessmentScoringDataException extends RuntimeException {
    public AssessmentScoringDataException(String message) {
        super(message);
    }

    public AssessmentScoringDataException(Throwable cause) {
        super("Dữ liệu đã chốt chưa đủ điều kiện để tính điểm.", cause);
    }
}
