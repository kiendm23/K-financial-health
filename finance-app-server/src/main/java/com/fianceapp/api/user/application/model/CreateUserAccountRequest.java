package com.fianceapp.api.user.application.model;

/** Internal command. Callers must hash the password before passing it to this use case. */
public record CreateUserAccountRequest(String fullName, String email, String phoneNumber, String passwordHash) {
    @Override
    public String toString() {
        return "CreateUserAccountRequest[credentials=REDACTED]";
    }
}
