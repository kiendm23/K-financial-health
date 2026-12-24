package com.fianceapp.api.user.infrastructure.persistence.repository;

import com.fianceapp.api.user.domain.model.Role;
import com.fianceapp.api.user.infrastructure.persistence.entity.UserJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, Long> {
    Optional<UserJpaEntity> findByIdAndRole(Long id, Role role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserJpaEntity u where u.id = :id")
    Optional<UserJpaEntity> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserJpaEntity u where u.id = :id and u.role = :role")
    Optional<UserJpaEntity> findByIdAndRoleForUpdate(@Param("id") Long id, @Param("role") Role role);

    @Query("""
            select u from UserJpaEntity u
            where u.role = :role and (:active is null or coalesce(u.isActive, false) = :active)
            """)
    Page<UserJpaEntity> findByRoleAndStatus(@Param("role") Role role, @Param("active") Boolean active, Pageable pageable);

    Optional<UserJpaEntity> findByEmail(String email);
    Optional<UserJpaEntity> findByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
}
