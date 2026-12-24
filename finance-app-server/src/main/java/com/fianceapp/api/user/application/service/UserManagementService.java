package com.fianceapp.api.user.application.service;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.user.application.exception.UserError;
import com.fianceapp.api.user.application.exception.UserException;
import com.fianceapp.api.user.application.model.ManagedUserPageResponse;
import com.fianceapp.api.user.application.model.ManagedUserResponse;
import com.fianceapp.api.user.application.repository.UserRepository;
import com.fianceapp.api.user.application.usecase.UserManagementUseCase;
import com.fianceapp.api.user.domain.model.Role;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class UserManagementService implements UserManagementUseCase {
    private final UserRepository users;
    private final TransactionRunner transactions;
    private final Clock clock;

    public UserManagementService(UserRepository users, TransactionRunner transactions, Clock clock) {
        this.users = users;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public ManagedUserPageResponse list(Boolean active, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Trang phải từ 0 và kích thước trang từ 1 đến 100.");
        }
        return ManagedUserPageResponse.from(users.findByRole(Role.ROLE_USER, active, page, size), page, size);
    }

    @Override
    public ManagedUserResponse get(long userId) {
        requireValidId(userId);
        return users.findByIdAndRole(userId, Role.ROLE_USER).map(ManagedUserResponse::from)
                .orElseThrow(UserManagementService::userNotFound);
    }

    @Override
    public ManagedUserResponse changeStatus(long userId, boolean active) {
        requireValidId(userId);
        return transactions.required(() -> {
            var user = users.findByIdAndRoleForUpdate(userId, Role.ROLE_USER)
                    .orElseThrow(UserManagementService::userNotFound);
            if (user.active() == active) {
                return ManagedUserResponse.from(user);
            }
            var now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
            return ManagedUserResponse.from(users.save(user.withActiveStatus(active, now)));
        });
    }

    private static void requireValidId(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("ID tài khoản phải lớn hơn 0.");
        }
    }

    private static UserException userNotFound() {
        return new UserException(UserError.USER_NOT_FOUND, "Không tìm thấy tài khoản người dùng.");
    }
}
