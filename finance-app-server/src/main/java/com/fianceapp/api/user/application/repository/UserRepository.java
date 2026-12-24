package com.fianceapp.api.user.application.repository;

import com.fianceapp.api.user.application.model.UserPage;
import com.fianceapp.api.user.domain.model.Role;
import com.fianceapp.api.user.domain.model.User;

import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(Long id);
    Optional<User> findByIdForUpdate(Long id);
    Optional<User> findByIdAndRole(Long id, Role role);
    Optional<User> findByIdAndRoleForUpdate(Long id, Role role);
    UserPage findByRole(Role role, Boolean active, int page, int size);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    User save(User user);
}
