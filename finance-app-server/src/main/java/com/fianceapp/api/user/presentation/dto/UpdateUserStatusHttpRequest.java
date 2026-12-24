package com.fianceapp.api.user.presentation.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusHttpRequest(@NotNull(message = "Trạng thái là bắt buộc.") Boolean active) {
}
