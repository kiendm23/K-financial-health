package com.fianceapp.api.auth.application.usecase;

import com.fianceapp.api.auth.application.model.SignInRequest;
import com.fianceapp.api.auth.application.model.AuthResponse;

public interface SignInUseCase {
    AuthResponse signIn(SignInRequest request);
}
