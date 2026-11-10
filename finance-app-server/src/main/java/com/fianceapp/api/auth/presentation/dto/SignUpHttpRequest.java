package com.fianceapp.api.auth.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignUpHttpRequest(
        @NotBlank @Size(min = 3, max = 50) String fullName,
        @Email @Size(max = 255) String email,
        @NotBlank @Pattern(regexp = "^(?:0|\\+?84)[35789]\\d{8}$") String phoneNumber,
        @NotBlank @Size(min = 6, max = 40) String password
) {
    @Override
    public String toString() {
        return "SignUpHttpRequest[credentials=REDACTED]";
    }
}
