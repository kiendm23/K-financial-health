package com.fianceapp.api.user.application.model;

import com.fianceapp.api.user.domain.model.User;

/** Internal account view for authentication adapters; never returned by an HTTP controller. */
public record UserAccountView(Long id, String username, String passwordHash, String fullName,
                              String role, boolean active, String avatarUrl) {
    public static UserAccountView from(User user) {
        return new UserAccountView(user.id(), user.username(), user.passwordHash(), user.fullName(),
                user.role().name(), user.active(), user.avatarUrl());
    }

    @Override
    public String toString() {
        return "UserAccountView[id=" + id + ", role=" + role + ", active=" + active + "]";
    }
}
