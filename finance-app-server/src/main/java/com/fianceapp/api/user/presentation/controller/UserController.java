package com.fianceapp.api.user.presentation.controller;

import com.fianceapp.api.user.application.model.UpdateProfileRequest;
import com.fianceapp.api.user.application.model.UserProfileResponse;
import com.fianceapp.api.user.application.usecase.ProfileUseCase;
import com.fianceapp.api.common.security.AuthenticatedUser;
import com.fianceapp.api.user.presentation.dto.UpdateProfileHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final ProfileUseCase profiles;

    public UserController(ProfileUseCase profiles) {
        this.profiles = profiles;
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMe(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(profiles.getProfile(principal.id()));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMe(
            @AuthenticationPrincipal AuthenticatedUser principal, @Valid @RequestBody UpdateProfileHttpRequest request) {
        return ResponseEntity.ok(profiles.updateProfile(principal.id(),
                new UpdateProfileRequest(request.fullName(), request.avatarUrl())));
    }
}
