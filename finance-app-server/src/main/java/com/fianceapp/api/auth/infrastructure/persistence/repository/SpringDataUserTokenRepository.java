package com.fianceapp.api.auth.infrastructure.persistence.repository;

import com.fianceapp.api.auth.infrastructure.persistence.entity.UserTokenJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface SpringDataUserTokenRepository extends JpaRepository<UserTokenJpaEntity, Long> {
    Optional<UserTokenJpaEntity> findByTokenAndTokenType(String token, UserTokenJpaEntity.TokenType tokenType);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("""
            update UserTokenJpaEntity t set t.isRevoked = true, t.updatedAt = :now
            where t.token = :token and t.tokenType = :type
              and t.isRevoked = false and t.expiresAt > :now
            """)
    int revokeIfUsable(@Param("token") String token, @Param("now") LocalDateTime now,
                       @Param("type") UserTokenJpaEntity.TokenType type);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("update UserTokenJpaEntity t set t.isRevoked = true where t.token = :token and t.tokenType = :type")
    int revoke(@Param("token") String token, @Param("type") UserTokenJpaEntity.TokenType type);
}
