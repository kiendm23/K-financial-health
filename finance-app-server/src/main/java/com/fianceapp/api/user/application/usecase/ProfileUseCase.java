package com.fianceapp.api.user.application.usecase;

import com.fianceapp.api.user.application.model.UpdateProfileRequest;
import com.fianceapp.api.user.application.model.UserProfileResponse;

public interface ProfileUseCase {
    UserProfileResponse getProfile(Long userId);
    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);
}
