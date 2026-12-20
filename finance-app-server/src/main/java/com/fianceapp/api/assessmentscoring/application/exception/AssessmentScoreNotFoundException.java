package com.fianceapp.api.assessmentscoring.application.exception;

public class AssessmentScoreNotFoundException extends RuntimeException {
    public AssessmentScoreNotFoundException() {
        super("Kỳ đánh giá chưa có kết quả chấm điểm.");
    }
}
