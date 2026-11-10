package com.fianceapp.api.auth.domain.model;

import java.time.LocalDateTime;

public record RefreshToken(Long id, Long userId, String token, LocalDateTime expiresAt, boolean revoked) {
    public boolean isUsableAt(LocalDateTime now) {
        return !revoked && expiresAt.isAfter(now);
    }

    @Override
    public String toString() {
        return "RefreshToken[id=" + id + ", userId=" + userId + ", revoked=" + revoked + "]";
    }
}
