package com.fianceapp.api.auth.infrastructure.persistence.entity;

import com.fianceapp.api.auth.domain.model.RefreshToken;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "user_tokens", uniqueConstraints = @UniqueConstraint(columnNames = "token"))
public class UserTokenJpaEntity {
    public enum TokenType { REFRESH }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(nullable = false, unique = true, length = 512)
    private String token;
    @Enumerated(EnumType.STRING)
    @Column(name = "token_type")
    private TokenType tokenType;
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    @Column(name = "is_revoked")
    private Boolean isRevoked;
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public static UserTokenJpaEntity from(RefreshToken token) {
        UserTokenJpaEntity entity = new UserTokenJpaEntity();
        entity.id = token.id();
        entity.userId = token.userId();
        entity.token = token.token();
        entity.tokenType = TokenType.REFRESH;
        entity.expiresAt = token.expiresAt();
        entity.isRevoked = token.revoked();
        return entity;
    }

    public RefreshToken toDomain() {
        return new RefreshToken(id, userId, token, expiresAt, !Boolean.FALSE.equals(isRevoked));
    }
}
