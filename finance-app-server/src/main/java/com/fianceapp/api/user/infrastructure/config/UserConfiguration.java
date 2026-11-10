package com.fianceapp.api.user.infrastructure.config;

import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.user.application.repository.UserRepository;
import com.fianceapp.api.user.application.service.ProfileService;
import com.fianceapp.api.user.application.service.UserAccountService;
import com.fianceapp.api.user.application.usecase.ProfileUseCase;
import com.fianceapp.api.user.application.usecase.UserAccountUseCase;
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
}
