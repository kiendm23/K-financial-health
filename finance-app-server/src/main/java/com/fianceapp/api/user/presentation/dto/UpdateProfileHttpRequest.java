package com.fianceapp.api.user.presentation.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileHttpRequest(@Size(min = 1, max = 100) String fullName,
                                       @Size(max = 255) String avatarUrl) {
}
