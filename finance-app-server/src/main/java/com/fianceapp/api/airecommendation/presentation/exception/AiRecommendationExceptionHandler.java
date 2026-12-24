package com.fianceapp.api.airecommendation.presentation.exception;

import com.fianceapp.api.airecommendation.application.exception.AiRecommendationException;
import com.fianceapp.api.airecommendation.presentation.controller.AiRecommendationController;
import com.fianceapp.api.assessmentscoring.application.exception.AssessmentScoreNotFoundException;
import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = AiRecommendationController.class)
public class AiRecommendationExceptionHandler {
    @ExceptionHandler(AssessmentNotFoundException.class)
    public ResponseEntity<ApiError> assessmentNotFound(AssessmentNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("ASSESSMENT_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(AssessmentScoreNotFoundException.class)
    public ResponseEntity<ApiError> scoreNotFound(AssessmentScoreNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("ASSESSMENT_SCORE_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(AiRecommendationException.class)
    public ResponseEntity<ApiError> recommendationError(AiRecommendationException exception) {
        var status = switch (exception.reason()) {
            case RECOMMENDATION_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case RECOMMENDATION_IN_PROGRESS -> HttpStatus.CONFLICT;
            case RECOMMENDATION_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case RECOMMENDATION_INVALID_RESPONSE -> HttpStatus.BAD_GATEWAY;
        };
        return ResponseEntity.status(status).body(new ApiError(exception.reason().name(), exception.getMessage()));
    }
}
