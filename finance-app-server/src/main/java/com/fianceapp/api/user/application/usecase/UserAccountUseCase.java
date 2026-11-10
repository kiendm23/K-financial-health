package com.fianceapp.api.user.application.usecase;

import com.fianceapp.api.user.application.model.CreateUserAccountRequest;
import com.fianceapp.api.user.application.model.UserAccountView;

import java.util.Optional;

/** Public application boundary for other modules; persistence details remain private to user. */
public interface UserAccountUseCase {
    Optional<UserAccountView> findById(Long id);
    Optional<UserAccountView> findByEmail(String email);
    Optional<UserAccountView> findByPhoneNumber(String phoneNumber);
    UserAccountView create(CreateUserAccountRequest request);
}
