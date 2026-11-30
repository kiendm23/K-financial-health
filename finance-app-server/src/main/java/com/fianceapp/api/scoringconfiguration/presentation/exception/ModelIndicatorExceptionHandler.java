package com.fianceapp.api.scoringconfiguration.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.scoringconfiguration.application.exception.CriterionInactiveException;
import com.fianceapp.api.scoringconfiguration.application.exception.FormulaNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.IndicatorNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelCriterionNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelIndicatorAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelIndicatorHasResultsException;
import com.fianceapp.api.scoringconfiguration.application.exception.ModelIndicatorNotFoundException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotEditableException;
import com.fianceapp.api.scoringconfiguration.application.exception.ScoringModelVersionNotFoundException;
import com.fianceapp.api.scoringconfiguration.presentation.controller.ModelIndicatorController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ModelIndicatorController.class)
public class ModelIndicatorExceptionHandler {
    @ExceptionHandler(ModelIndicatorAlreadyExistsException.class)
    public ResponseEntity<ApiError> duplicate(ModelIndicatorAlreadyExistsException exception) {
        return ResponseEntity.status(409).body(new ApiError("MODEL_INDICATOR_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(ModelIndicatorNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ModelIndicatorNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("MODEL_INDICATOR_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(ModelIndicatorHasResultsException.class)
    public ResponseEntity<ApiError> hasResults(ModelIndicatorHasResultsException exception) {
        return ResponseEntity.status(409).body(new ApiError("MODEL_INDICATOR_HAS_RESULTS", exception.getMessage()));
    }

    @ExceptionHandler(ModelCriterionNotFoundException.class)
    public ResponseEntity<ApiError> criterionConfigurationNotFound(ModelCriterionNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("MODEL_CRITERION_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(CriterionInactiveException.class)
    public ResponseEntity<ApiError> inactiveCriterion(CriterionInactiveException exception) {
        return ResponseEntity.status(409).body(new ApiError("CRITERION_INACTIVE", exception.getMessage()));
    }

    @ExceptionHandler(IndicatorNotFoundException.class)
    public ResponseEntity<ApiError> indicatorNotFound(IndicatorNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("INDICATOR_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(FormulaNotFoundException.class)
    public ResponseEntity<ApiError> formulaNotFound(FormulaNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("FORMULA_NOT_FOUND", exception.getMessage()));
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
