package com.fianceapp.api.user.application.model;

import com.fianceapp.api.user.domain.model.User;

import java.time.LocalDateTime;

public record ManagedUserResponse(String userId, String fullName, String email, String phoneNumber,
                                  boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static ManagedUserResponse from(User user) {
        return new ManagedUserResponse(user.id().toString(), user.fullName(), user.email(), user.phoneNumber(),
                user.active(), user.createdAt(), user.updatedAt());
    }
}
