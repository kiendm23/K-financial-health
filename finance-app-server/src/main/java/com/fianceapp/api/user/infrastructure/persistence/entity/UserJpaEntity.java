package com.fianceapp.api.user.infrastructure.persistence.entity;

import com.fianceapp.api.user.domain.model.User;
import com.fianceapp.api.user.domain.model.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email"), @UniqueConstraint(columnNames = "phone_number")})
public class UserJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    @Column(name = "password_hash")
    private String passwordHash;
    @Column(name = "full_name", length = 100)
    private String fullName;
    @Enumerated(EnumType.STRING)
    private Role role;
    @Column(name = "is_active")
    private Boolean isActive;
    @Column(name = "avatar_url")
    private String avatarUrl;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public static UserJpaEntity from(User account) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.id = account.id();
        entity.email = account.email();
        entity.phoneNumber = account.phoneNumber();
        entity.passwordHash = account.passwordHash();
        entity.fullName = account.fullName();
        entity.role = account.role();
        entity.isActive = account.active();
        entity.avatarUrl = account.avatarUrl();
        entity.createdAt = account.createdAt();
        entity.updatedAt = account.updatedAt();
        return entity;
    }

    public User toDomain() {
        return new User(id, email, phoneNumber, passwordHash, fullName,
                role == null ? Role.ROLE_USER : role, Boolean.TRUE.equals(isActive),
                avatarUrl, createdAt, updatedAt);
    }
}
