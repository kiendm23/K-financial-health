package com.fianceapp.api.scoringconfiguration.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionCodeAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotEditableException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.presentation.controller.ScoringModelVersionController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ScoringModelVersionController.class)
public class ScoringModelVersionExceptionHandler {
    @ExceptionHandler(ScoringModelVersionCodeAlreadyExistsException.class)
    public ResponseEntity<ApiError> duplicateVersionCode(ScoringModelVersionCodeAlreadyExistsException exception) {
        return ResponseEntity.status(409)
                .body(new ApiError("SCORING_MODEL_VERSION_CODE_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(ScoringModelVersionNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ScoringModelVersionNotFoundException exception) {
        return ResponseEntity.status(404)
                .body(new ApiError("SCORING_MODEL_VERSION_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(ScoringModelVersionNotEditableException.class)
    public ResponseEntity<ApiError> notEditable(ScoringModelVersionNotEditableException exception) {
        return ResponseEntity.status(409)
                .body(new ApiError("SCORING_MODEL_VERSION_NOT_EDITABLE", exception.getMessage()));
    }
}
