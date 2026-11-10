package com.fianceapp.api.auth.application.repository;

import com.fianceapp.api.auth.domain.model.RefreshToken;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RefreshTokenRepository {
    Optional<RefreshToken> findByToken(String token);
    RefreshToken save(RefreshToken token);

    /** Atomically consumes a usable token; only one concurrent rotation may succeed. */
    boolean revokeIfUsable(String token, LocalDateTime now);

    void revoke(String token);
}
