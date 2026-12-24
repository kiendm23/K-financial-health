package com.fianceapp.api.user.application.service;

import com.fianceapp.api.user.application.exception.UserError;
import com.fianceapp.api.user.application.exception.UserException;
import com.fianceapp.api.user.application.model.UpdateProfileRequest;
import com.fianceapp.api.user.application.model.UserProfileResponse;
import com.fianceapp.api.user.application.repository.UserRepository;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.user.application.usecase.ProfileUseCase;
import com.fianceapp.api.user.domain.model.User;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public class ProfileService implements ProfileUseCase {
    private final UserRepository users;
    private final TransactionRunner transactions;
    private final Clock clock;

    public ProfileService(UserRepository users, TransactionRunner transactions, Clock clock) {
        this.users = Objects.requireNonNull(users);
        this.transactions = Objects.requireNonNull(transactions);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public UserProfileResponse getProfile(Long userId) {
        return UserProfileResponse.from(requireActiveUser(users.findById(userId)));
    }

    @Override
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        Objects.requireNonNull(request, "Dữ liệu cập nhật không được null.");
        return transactions.required(() -> {
            var user = requireActiveUser(users.findByIdForUpdate(userId));
            var updated = user.updateProfile(request.fullName(), request.avatarUrl(), LocalDateTime.now(clock));
            return UserProfileResponse.from(users.save(updated));
        });
    }

    private static User requireActiveUser(Optional<User> account) {
        User user = account.orElseThrow(() ->
                new UserException(UserError.USER_NOT_FOUND, "Không tìm thấy người dùng."));
        if (!user.active()) {
            throw new UserException(UserError.ACCOUNT_DISABLED, "Tài khoản đã bị vô hiệu hóa.");
        }
        return user;
    }
}
