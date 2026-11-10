package com.fianceapp.api.user.application.exception;

public class UserException extends RuntimeException {
    private final UserError error;

    public UserException(UserError error, String message) {
        super(message);
        this.error = error;
    }

    public UserError getError() {
        return error;
    }
}
