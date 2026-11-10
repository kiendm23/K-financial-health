package com.fianceapp.api.auth.application.usecase;

public interface SignOutUseCase {
    void signOut(String refreshToken);
}
