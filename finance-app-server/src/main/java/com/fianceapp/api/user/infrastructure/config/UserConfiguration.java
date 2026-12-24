package com.fianceapp.api.user.infrastructure.config;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.user.application.repository.UserRepository;
import com.fianceapp.api.user.application.service.ProfileService;
import com.fianceapp.api.user.application.service.UserAccountService;
import com.fianceapp.api.user.application.service.UserManagementService;
import com.fianceapp.api.user.application.usecase.ProfileUseCase;
import com.fianceapp.api.user.application.usecase.UserAccountUseCase;
import com.fianceapp.api.user.application.usecase.UserManagementUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class UserConfiguration {
    @Bean
    public UserAccountUseCase userAccountUseCase(UserRepository users, TransactionRunner transactions, Clock clock) {
        return new UserAccountService(users, transactions, clock);
    }

    @Bean
    public ProfileUseCase profileUseCase(UserRepository users, TransactionRunner transactions, Clock clock) {
        return new ProfileService(users, transactions, clock);
    }

    @Bean
    public UserManagementUseCase userManagementUseCase(UserRepository users, TransactionRunner transactions, Clock clock) {
        return new UserManagementService(users, transactions, clock);
    }
}
