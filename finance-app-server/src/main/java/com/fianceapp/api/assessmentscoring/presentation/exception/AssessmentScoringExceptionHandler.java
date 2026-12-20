package com.fianceapp.api.assessmentscoring.presentation.exception;

import com.fianceapp.api.assessmentscoring.application.exception.AssessmentScoreNotFoundException;
import com.fianceapp.api.assessmentscoring.application.exception.AssessmentScoringDataException;
import com.fianceapp.api.assessmentscoring.application.exception.ScoringConfigurationUnavailableException;
import com.fianceapp.api.assessmentscoring.presentation.controller.AssessmentScoringController;
import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.financialassessment.application.exception.AssessmentInputsNotCapturedException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotEditableException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = AssessmentScoringController.class)
public class AssessmentScoringExceptionHandler {
    @ExceptionHandler(AssessmentNotFoundException.class)
    public ResponseEntity<ApiError> assessmentNotFound(AssessmentNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("ASSESSMENT_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(AssessmentScoreNotFoundException.class)
    public ResponseEntity<ApiError> resultNotFound(AssessmentScoreNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("ASSESSMENT_SCORE_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(AssessmentInputsNotCapturedException.class)
    public ResponseEntity<ApiError> inputsNotCaptured(AssessmentInputsNotCapturedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("ASSESSMENT_INPUTS_NOT_CAPTURED", exception.getMessage()));
    }

    @ExceptionHandler(AssessmentNotEditableException.class)
    public ResponseEntity<ApiError> notReadyToScore() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("ASSESSMENT_NOT_READY_TO_SCORE", "Kỳ đánh giá chưa thể chấm điểm ở trạng thái hiện tại."));
    }

    @ExceptionHandler(ScoringConfigurationUnavailableException.class)
    public ResponseEntity<ApiError> configurationUnavailable() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("SCORING_CONFIGURATION_UNAVAILABLE",
                        "Cấu hình của kỳ đánh giá chưa sẵn sàng. Vui lòng liên hệ quản trị viên."));
    }

    @ExceptionHandler(AssessmentScoringDataException.class)
    public ResponseEntity<ApiError> invalidInputs(AssessmentScoringDataException exception) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError("ASSESSMENT_SCORING_DATA_INVALID", exception.getMessage()));
    }
}
