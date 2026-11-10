package com.fianceapp.api.auth.application.usecase;

import com.fianceapp.api.auth.application.model.AuthResponse;

public interface RefreshTokenUseCase {
    AuthResponse refresh(String refreshToken);
}
