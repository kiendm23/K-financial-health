package com.fianceapp.api.user.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.user.application.exception.UserError;
import com.fianceapp.api.user.application.exception.UserException;
import com.fianceapp.api.user.application.model.CreateUserAccountRequest;
import com.fianceapp.api.user.application.model.UserAccountView;
import com.fianceapp.api.user.application.repository.UserRepository;
import com.fianceapp.api.user.application.usecase.UserAccountUseCase;
import com.fianceapp.api.user.domain.model.User;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public class UserAccountService implements UserAccountUseCase {
    private final UserRepository users;
    private final TransactionRunner transactions;
    private final Clock clock;

    public UserAccountService(UserRepository users, TransactionRunner transactions, Clock clock) {
        this.users = Objects.requireNonNull(users);
        this.transactions = Objects.requireNonNull(transactions);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Optional<UserAccountView> findById(Long id) {
        return users.findById(id).map(UserAccountView::from);
    }

    @Override
    public Optional<UserAccountView> findByEmail(String email) {
        return users.findByEmail(email).map(UserAccountView::from);
    }

    @Override
    public Optional<UserAccountView> findByPhoneNumber(String phoneNumber) {
        return users.findByPhoneNumber(phoneNumber).map(UserAccountView::from);
    }

    @Override
    public UserAccountView create(CreateUserAccountRequest request) {
        Objects.requireNonNull(request, "Dữ liệu tài khoản không được null.");
        return transactions.required(() -> {
            User user = User.register(request.email(), request.phoneNumber(), request.passwordHash(),
                    request.fullName(), LocalDateTime.now(clock));
            if (user.email() != null && users.existsByEmail(user.email())) {
                throw new UserException(UserError.EXISTED_EMAIL, "Email đã được sử dụng.");
            }
            if (users.existsByPhoneNumber(user.phoneNumber())) {
                throw new UserException(UserError.EXISTED_PHONE_NUMBER, "Số điện thoại đã được sử dụng.");
            }
            return UserAccountView.from(users.save(user));
        });
    }
}
