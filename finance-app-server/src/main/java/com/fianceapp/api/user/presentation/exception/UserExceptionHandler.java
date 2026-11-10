package com.fianceapp.api.user.presentation.exception;

import com.fianceapp.api.common.presentation.response.ApiError;
import com.fianceapp.api.user.application.exception.UserException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class UserExceptionHandler {
    @ExceptionHandler(UserException.class)
    public ResponseEntity<ApiError> userError(UserException exception) {
        int status = switch (exception.getError()) {
            case EXISTED_EMAIL, EXISTED_PHONE_NUMBER -> 409;
            case ACCOUNT_DISABLED -> 403;
            case USER_NOT_FOUND -> 404;
        };
        return ResponseEntity.status(status).body(new ApiError(exception.getError().name(), exception.getMessage()));
    }
}
