package com.fianceapp.api.auth.application.model;

public record CreateAccountRequest(String fullName, String email, String phoneNumber, String passwordHash) {
    @Override
    public String toString() {
        return "CreateAccountRequest[credentials=REDACTED]";
    }
}
