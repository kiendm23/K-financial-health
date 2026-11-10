package com.fianceapp.api.user.application.model;

import com.fianceapp.api.user.domain.model.User;

import java.time.LocalDateTime;

public record UserProfileResponse(Long userId, String fullName, String email, String phoneNumber,
                                  boolean isActive, String role, LocalDateTime createdAt, String avatarUrl) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(user.id(), user.fullName(), user.email(), user.phoneNumber(),
                user.active(), user.role().name(), user.createdAt(), user.avatarUrl());
    }
}
