package com.fianceapp.api.user.presentation.controller;

import com.fianceapp.api.user.application.model.ManagedUserPageResponse;
import com.fianceapp.api.user.application.model.ManagedUserResponse;
import com.fianceapp.api.user.application.usecase.UserManagementUseCase;
import com.fianceapp.api.user.presentation.dto.UpdateUserStatusHttpRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class UserManagementController {
    private final UserManagementUseCase management;

    public UserManagementController(UserManagementUseCase management) {
        this.management = management;
    }

    @GetMapping
    public ManagedUserPageResponse list(@RequestParam(required = false) Boolean active,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return management.list(active, page, size);
    }

    @GetMapping("/{userId}")
    public ManagedUserResponse get(@PathVariable long userId) {
        return management.get(userId);
    }

    @PatchMapping("/{userId}/status")
    public ManagedUserResponse changeStatus(@PathVariable long userId,
                                            @Valid @RequestBody UpdateUserStatusHttpRequest request) {
        return management.changeStatus(userId, request.active());
    }
}
