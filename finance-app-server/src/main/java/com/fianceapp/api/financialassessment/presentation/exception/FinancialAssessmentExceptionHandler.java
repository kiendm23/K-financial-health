package com.fianceapp.api.financialassessment.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.financialassessment.application.exception.AssessmentInputsChangedException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentInputsNotCapturedException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotEditableException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentNotFoundException;
import com.fianceapp.api.financialassessment.application.exception.AssessmentUnavailableException;
import com.fianceapp.api.financialassessment.application.exception.InvalidAssessmentInputsException;
import com.fianceapp.api.financialassessment.application.model.InputValidationError;
import com.fianceapp.api.financialassessment.presentation.controller.FinancialAssessmentController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice(basePackageClasses = FinancialAssessmentController.class)
public class FinancialAssessmentExceptionHandler {
    @ExceptionHandler(InvalidAssessmentInputsException.class)
    public ResponseEntity<InvalidInputsResponse> invalidInputs(InvalidAssessmentInputsException exception) {
        var response = new InvalidInputsResponse("ASSESSMENT_INPUTS_INVALID", exception.getMessage(),
                exception.getErrors());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
    }

    @ExceptionHandler(AssessmentInputsChangedException.class)
    public ResponseEntity<ApiError> inputsChanged(AssessmentInputsChangedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("ASSESSMENT_INPUTS_CHANGED", exception.getMessage()));
    }

    @ExceptionHandler(AssessmentInputsNotCapturedException.class)
    public ResponseEntity<ApiError> inputsNotCaptured(AssessmentInputsNotCapturedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("ASSESSMENT_INPUTS_NOT_CAPTURED", exception.getMessage()));
    }

    @ExceptionHandler(AssessmentNotEditableException.class)
    public ResponseEntity<ApiError> notEditable(AssessmentNotEditableException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("ASSESSMENT_NOT_EDITABLE", exception.getMessage()));
    }

    @ExceptionHandler(AssessmentNotFoundException.class)
    public ResponseEntity<ApiError> notFound(AssessmentNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("ASSESSMENT_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> invalidParameter(MethodArgumentTypeMismatchException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("VALIDATION_ERROR", "Tham số " + exception.getName() + " không hợp lệ"));
    }

    @ExceptionHandler(AssessmentUnavailableException.class)
    public ResponseEntity<ApiError> unavailable(AssessmentUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("ASSESSMENT_UNAVAILABLE", exception.getMessage()));
    }

    private record InvalidInputsResponse(String code, String message, List<InputValidationError> errors) {
    }
}
