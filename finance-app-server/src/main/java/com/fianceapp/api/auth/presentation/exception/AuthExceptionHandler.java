package com.fianceapp.api.auth.presentation.exception;

import com.fianceapp.api.auth.application.exception.AuthException;
import com.fianceapp.api.common.presentation.response.ApiError;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiError> authError(AuthException exception) {
        int status = switch (exception.getError()) {
            case BAD_CREDENTIALS, TOKEN_MISSING -> 401;
            case ACCOUNT_DISABLED, REFRESH_FAILED -> 403;
        };
        return ResponseEntity.status(status).body(new ApiError(exception.getError().name(), exception.getMessage()));
    }
}
