package com.fianceapp.api.auth.application.usecase;

import com.fianceapp.api.auth.application.model.AuthResponse;
import com.fianceapp.api.auth.application.model.SignInRequest;
import com.fianceapp.api.auth.application.model.SignUpRequest;

public interface AuthUseCase {
    AuthResponse signUp(SignUpRequest request);

    AuthResponse signIn(SignInRequest request);

    AuthResponse refresh(String refreshToken);

    void signOut(String refreshToken);
}