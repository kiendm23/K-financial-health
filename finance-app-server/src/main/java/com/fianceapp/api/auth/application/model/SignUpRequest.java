package com.fianceapp.api.auth.application.model;

public record SignUpRequest(String fullName, String email, String phoneNumber, String password) {
    public SignUpRequest {
        if (password == null || password.isBlank() || password.length() < 6 || password.length() > 40) {
            throw new IllegalArgumentException("Mật khẩu phải có từ 6 đến 40 ký tự.");
        }
    }

    @Override
    public String toString() {
        return "SignUpRequest[credentials=REDACTED]";
    }
}
