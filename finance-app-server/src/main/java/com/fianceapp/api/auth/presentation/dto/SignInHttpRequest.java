package com.fianceapp.api.auth.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record SignInHttpRequest(@NotBlank String username, @NotBlank String password) {
    @Override
    public String toString() {
        return "SignInHttpRequest[credentials=REDACTED]";
    }
}
