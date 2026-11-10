package com.fianceapp.api.auth.infrastructure.config;

import com.fianceapp.api.auth.application.gateway.AccountGateway;
import com.fianceapp.api.auth.application.repository.RefreshTokenRepository;
import com.fianceapp.api.auth.application.security.PasswordHasher;
import com.fianceapp.api.auth.application.security.TokenIssuer;
import com.fianceapp.api.auth.application.service.AuthService;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AuthConfiguration {
    @Bean
    public AuthService authService(AccountGateway accounts, RefreshTokenRepository refreshTokens,
                                   PasswordHasher passwords, TokenIssuer tokenIssuer,
                                   TransactionRunner transactions, Clock clock) {
        return new AuthService(accounts, refreshTokens, passwords, tokenIssuer, transactions, clock);
    }

}
