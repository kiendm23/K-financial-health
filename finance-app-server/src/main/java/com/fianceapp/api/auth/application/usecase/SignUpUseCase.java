package com.fianceapp.api.auth.application.usecase;

import com.fianceapp.api.auth.application.model.AuthResponse;
import com.fianceapp.api.auth.application.model.SignUpRequest;

public interface SignUpUseCase {
    AuthResponse signUp(SignUpRequest request);
}
