package com.fianceapp.api.auth.application.model;

public record SignInRequest(String username, String password) {
    public SignInRequest {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Tài khoản và mật khẩu không được để trống.");
        }
        username = username.strip();
    }

    @Override
    public String toString() {
        return "SignInRequest[credentials=REDACTED]";
    }
}
