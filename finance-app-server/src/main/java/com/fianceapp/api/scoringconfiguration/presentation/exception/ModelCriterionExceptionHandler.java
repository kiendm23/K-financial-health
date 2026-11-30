package com.fianceapp.api.scoringconfiguration.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionInactiveException;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionHasIndicatorsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotEditableException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.presentation.controller.ModelCriterionController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ModelCriterionController.class)
public class ModelCriterionExceptionHandler {
    @ExceptionHandler(ModelCriterionAlreadyExistsException.class)
    public ResponseEntity<ApiError> duplicate(ModelCriterionAlreadyExistsException exception) {
        return ResponseEntity.status(409).body(new ApiError("MODEL_CRITERION_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(ModelCriterionNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ModelCriterionNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("MODEL_CRITERION_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(CriterionInactiveException.class)
    public ResponseEntity<ApiError> inactiveCriterion(CriterionInactiveException exception) {
        return ResponseEntity.status(409).body(new ApiError("CRITERION_INACTIVE", exception.getMessage()));
    }

    @ExceptionHandler(CriterionNotFoundException.class)
    public ResponseEntity<ApiError> criterionNotFound(CriterionNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("CRITERION_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(ModelCriterionHasIndicatorsException.class)
    public ResponseEntity<ApiError> hasIndicators(ModelCriterionHasIndicatorsException exception) {
        return ResponseEntity.status(409).body(new ApiError("MODEL_CRITERION_HAS_INDICATORS", exception.getMessage()));
    }

    @ExceptionHandler(ScoringModelVersionNotFoundException.class)
    public ResponseEntity<ApiError> versionNotFound(ScoringModelVersionNotFoundException exception) {
        return ResponseEntity.status(404)
                .body(new ApiError("SCORING_MODEL_VERSION_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(ScoringModelVersionNotEditableException.class)
    public ResponseEntity<ApiError> versionNotEditable(ScoringModelVersionNotEditableException exception) {
        return ResponseEntity.status(409)
                .body(new ApiError("SCORING_MODEL_VERSION_NOT_EDITABLE", exception.getMessage()));
    }
}
