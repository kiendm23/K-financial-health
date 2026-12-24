package com.fianceapp.api.user.application.model;

import java.util.List;

public record ManagedUserPageResponse(List<ManagedUserResponse> content, int page, int size,
                                      long totalElements, long totalPages) {
    public static ManagedUserPageResponse from(UserPage users, int page, int size) {
        var content = users.users().stream().map(ManagedUserResponse::from).toList();
        return new ManagedUserPageResponse(content, page, size, users.totalElements(),
                Math.ceilDiv(users.totalElements(), size));
    }
}
