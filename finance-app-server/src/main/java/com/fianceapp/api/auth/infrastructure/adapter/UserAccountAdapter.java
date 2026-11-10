package com.fianceapp.api.auth.infrastructure.adapter;

import com.fianceapp.api.auth.application.gateway.AccountGateway;
import com.fianceapp.api.auth.application.model.CreateAccountRequest;
import com.fianceapp.api.auth.domain.model.Account;
import com.fianceapp.api.user.application.model.CreateUserAccountRequest;
import com.fianceapp.api.user.application.model.UserAccountView;
import com.fianceapp.api.user.application.usecase.UserAccountUseCase;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserAccountAdapter implements AccountGateway {
    private final UserAccountUseCase users;

    public UserAccountAdapter(UserAccountUseCase users) {
        this.users = users;
    }

    @Override
    public Optional<Account> findById(Long id) {
        return users.findById(id).map(UserAccountAdapter::toAccount);
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return users.findByEmail(email).map(UserAccountAdapter::toAccount);
    }

    @Override
    public Optional<Account> findByPhoneNumber(String phoneNumber) {
        return users.findByPhoneNumber(phoneNumber).map(UserAccountAdapter::toAccount);
    }

    @Override
    public Account create(CreateAccountRequest request) {
        return toAccount(users.create(new CreateUserAccountRequest(request.fullName(), request.email(),
                request.phoneNumber(), request.passwordHash())));
    }

    private static Account toAccount(UserAccountView user) {
        return new Account(user.id(), user.username(), user.passwordHash(), user.fullName(),
                user.role(), user.active(), user.avatarUrl());
    }
}
