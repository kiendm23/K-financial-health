package com.fianceapp.api.auth.domain.model;

/** Authentication projection; the user module owns the persisted user and profile. */
public record Account(Long id, String username, String passwordHash, String fullName,
                      String role, boolean active, String avatarUrl) {
    @Override
    public String toString() {
        return "Account[id=" + id + ", role=" + role + ", active=" + active + "]";
    }
}
