package com.fianceapp.api.scoringconfiguration.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.IndicatorCodeAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.IndicatorNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.fianceapp.api.scoringconfiguration.presentation.controller")
public class IndicatorExceptionHandler {
    @ExceptionHandler(IndicatorCodeAlreadyExistsException.class)
    public ResponseEntity<ApiError> duplicateCode(IndicatorCodeAlreadyExistsException exception) {
        return ResponseEntity.status(409).body(new ApiError("INDICATOR_CODE_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(CriterionNotFoundException.class)
    public ResponseEntity<ApiError> criterionNotFound(CriterionNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("CRITERION_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(IndicatorNotFoundException.class)
    public ResponseEntity<ApiError> indicatorNotFound(IndicatorNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("INDICATOR_NOT_FOUND", exception.getMessage()));
    }
}
