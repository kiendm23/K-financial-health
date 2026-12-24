package com.fianceapp.api.user.application.model;

import com.fianceapp.api.user.domain.model.User;

import java.util.List;

public record UserPage(List<User> users, long totalElements) {
    public UserPage {
        users = List.copyOf(users);
    }
}
