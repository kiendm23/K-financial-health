package com.fianceapp.api.user.infrastructure.persistence.adapter;

import com.fianceapp.api.user.application.model.UserPage;
import com.fianceapp.api.user.application.repository.UserRepository;
import com.fianceapp.api.user.domain.model.Role;
import com.fianceapp.api.user.domain.model.User;
import com.fianceapp.api.user.infrastructure.persistence.entity.UserJpaEntity;
import com.fianceapp.api.user.infrastructure.persistence.repository.SpringDataUserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserPersistenceAdapter implements UserRepository {
    private final SpringDataUserRepository repository;

    public UserPersistenceAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findByIdForUpdate(Long id) {
        return repository.findByIdForUpdate(id).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findByIdAndRole(Long id, Role role) {
        return repository.findByIdAndRole(id, role).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findByIdAndRoleForUpdate(Long id, Role role) {
        return repository.findByIdAndRoleForUpdate(id, role).map(UserJpaEntity::toDomain);
    }

    @Override
    public UserPage findByRole(Role role, Boolean active, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        var result = repository.findByRoleAndStatus(role, active, pageable);
        return new UserPage(result.map(UserJpaEntity::toDomain).getContent(), result.getTotalElements());
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findByPhoneNumber(String phoneNumber) {
        return repository.findByPhoneNumber(phoneNumber).map(UserJpaEntity::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        return repository.existsByPhoneNumber(phoneNumber);
    }

    @Override
    public User save(User account) {
        return repository.saveAndFlush(UserJpaEntity.from(account)).toDomain();
    }
}
