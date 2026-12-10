package com.fianceapp.api.bill.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.bill.application.exception.BillNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.fianceapp.api.bill.presentation.controller")
public class BillExceptionHandler {
    @ExceptionHandler(BillNotFoundException.class)
    public ResponseEntity<ApiError> notFound(BillNotFoundException exception) {
        return ResponseEntity.status(404).body(new ApiError("BILL_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> invalidParameter(MethodArgumentTypeMismatchException exception) {
        return ResponseEntity.badRequest()
                .body(new ApiError("VALIDATION_ERROR", "Tham số " + exception.getName() + " không hợp lệ"));
    }
}
