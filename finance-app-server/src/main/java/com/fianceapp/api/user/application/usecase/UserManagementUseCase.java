package com.fianceapp.api.user.application.usecase;

import com.fianceapp.api.user.application.model.ManagedUserPageResponse;
import com.fianceapp.api.user.application.model.ManagedUserResponse;

public interface UserManagementUseCase {
    ManagedUserPageResponse list(Boolean active, int page, int size);
    ManagedUserResponse get(long userId);
    ManagedUserResponse changeStatus(long userId, boolean active);
}
