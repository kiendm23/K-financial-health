package com.fianceapp.api.scoringconfiguration.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.scoringconfiguration.application.exception.FormulaCodeVersionAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.FormulaNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.fianceapp.api.scoringconfiguration.presentation.controller")
public class FormulaExceptionHandler {
    @ExceptionHandler(FormulaCodeVersionAlreadyExistsException.class)
    public ResponseEntity<ApiError> duplicateCodeVersion(FormulaCodeVersionAlreadyExistsException exception) {
        return ResponseEntity.status(409)
                .body(new ApiError("FORMULA_CODE_VERSION_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(FormulaNotFoundException.class)
    public ResponseEntity<ApiError> notFound(FormulaNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("FORMULA_NOT_FOUND", exception.getMessage()));
    }
}
