package com.fianceapp.api.auth.application.gateway;

import com.fianceapp.api.auth.domain.model.Account;
import com.fianceapp.api.auth.application.model.CreateAccountRequest;

import java.util.Optional;

public interface AccountGateway {
    Optional<Account> findById(Long id);
    Optional<Account> findByEmail(String email);
    Optional<Account> findByPhoneNumber(String phoneNumber);
    Account create(CreateAccountRequest request);
}
