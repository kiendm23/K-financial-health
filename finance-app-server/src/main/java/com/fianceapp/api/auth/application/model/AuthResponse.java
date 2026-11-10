package com.fianceapp.api.auth.application.model;

import com.fianceapp.api.auth.domain.model.Account;

public record AuthResponse(Long userId, String username, String fullName, String role,
                           String accessToken, String refreshToken, String avatarUrl) {
    public static AuthResponse from(Account account, String accessToken, String refreshToken) {
        return new AuthResponse(account.id(), account.username(), account.fullName(), account.role(),
                accessToken, refreshToken, account.avatarUrl());
    }

    @Override
    public String toString() {
        return "AuthResponse[userId=" + userId + ", role=" + role + ", tokens=REDACTED]";
    }
}
