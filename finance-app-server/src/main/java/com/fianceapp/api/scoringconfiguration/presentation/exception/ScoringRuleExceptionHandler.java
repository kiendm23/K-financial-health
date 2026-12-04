package com.fianceapp.api.scoringconfiguration.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringRuleCodeVersionAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringRuleNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.fianceapp.api.scoringconfiguration.presentation.controller")
public class ScoringRuleExceptionHandler {
    @ExceptionHandler(ScoringRuleCodeVersionAlreadyExistsException.class)
    public ResponseEntity<ApiError> duplicateCodeVersion(ScoringRuleCodeVersionAlreadyExistsException exception) {
        return ResponseEntity.status(409)
                .body(new ApiError("SCORING_RULE_CODE_VERSION_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(ScoringRuleNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ScoringRuleNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("SCORING_RULE_NOT_FOUND", exception.getMessage()));
    }
}
