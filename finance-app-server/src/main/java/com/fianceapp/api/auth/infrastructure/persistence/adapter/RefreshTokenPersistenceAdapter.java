package com.fianceapp.api.auth.infrastructure.persistence.adapter;

import com.fianceapp.api.auth.application.repository.RefreshTokenRepository;
import com.fianceapp.api.auth.domain.model.RefreshToken;
import com.fianceapp.api.auth.infrastructure.persistence.entity.UserTokenJpaEntity;
import com.fianceapp.api.auth.infrastructure.persistence.repository.SpringDataUserTokenRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepository {
    private final SpringDataUserTokenRepository repository;

    public RefreshTokenPersistenceAdapter(SpringDataUserTokenRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return repository.findByTokenAndTokenType(token, UserTokenJpaEntity.TokenType.REFRESH)
                .map(UserTokenJpaEntity::toDomain);
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return repository.saveAndFlush(UserTokenJpaEntity.from(token)).toDomain();
    }

    @Override
    public boolean revokeIfUsable(String token, LocalDateTime now) {
        return repository.revokeIfUsable(token, now, UserTokenJpaEntity.TokenType.REFRESH) == 1;
    }

    @Override
    public void revoke(String token) {
        repository.revoke(token, UserTokenJpaEntity.TokenType.REFRESH);
    }
}
