package com.fianceapp.api.auth.application.service;

import com.fianceapp.api.auth.application.exception.AuthError;
import com.fianceapp.api.auth.application.exception.AuthException;
import com.fianceapp.api.auth.application.model.AuthResponse;
import com.fianceapp.api.auth.application.model.CreateAccountRequest;
import com.fianceapp.api.auth.application.model.SignInRequest;
import com.fianceapp.api.auth.application.model.SignUpRequest;
import com.fianceapp.api.auth.application.gateway.AccountGateway;
import com.fianceapp.api.auth.application.repository.RefreshTokenRepository;
import com.fianceapp.api.auth.application.security.PasswordHasher;
import com.fianceapp.api.auth.application.security.TokenIssuer;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.auth.application.usecase.*;
import com.fianceapp.api.auth.domain.model.Account;
import com.fianceapp.api.auth.domain.model.RefreshToken;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

public class AuthService implements SignInUseCase, SignUpUseCase, RefreshTokenUseCase, SignOutUseCase {
    private final AccountGateway accounts;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordHasher passwords;
    private final TokenIssuer tokenIssuer;
    private final TransactionRunner transactions;
    private final Clock clock;

    public AuthService(AccountGateway accounts, RefreshTokenRepository refreshTokens, PasswordHasher passwords,
                       TokenIssuer tokenIssuer, TransactionRunner transactions, Clock clock) {
        this.accounts = Objects.requireNonNull(accounts);
        this.refreshTokens = Objects.requireNonNull(refreshTokens);
        this.passwords = Objects.requireNonNull(passwords);
        this.tokenIssuer = Objects.requireNonNull(tokenIssuer);
        this.transactions = Objects.requireNonNull(transactions);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public AuthResponse signIn(SignInRequest request) {
        Objects.requireNonNull(request, "Dữ liệu đăng nhập không được null.");
        return transactions.required(() -> {
            Account account = (request.username().contains("@")
                    ? accounts.findByEmail(request.username())
                    : accounts.findByPhoneNumber(request.username()))
                    .filter(found -> passwords.matches(request.password(), found.passwordHash()))
                    .orElseThrow(() -> new AuthException(AuthError.BAD_CREDENTIALS,
                            "Tài khoản hoặc mật khẩu không chính xác."));
            requireActive(account);
            return issueSession(account);
        });
    }

    @Override
    public AuthResponse signUp(SignUpRequest request) {
        Objects.requireNonNull(request, "Dữ liệu đăng ký không được null.");
        return transactions.required(() -> {
            Account account = accounts.create(new CreateAccountRequest(request.fullName(), request.email(),
                    request.phoneNumber(), passwords.hash(request.password())));
            return issueSession(account);
        });
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AuthException(AuthError.TOKEN_MISSING, "Không tìm thấy refresh token.");
        }
        return transactions.required(() -> {
            LocalDateTime now = LocalDateTime.now(clock);
            RefreshToken oldToken = refreshTokens.findByToken(refreshToken)
                    .filter(token -> token.isUsableAt(now))
                    .orElseThrow(AuthService::invalidRefreshToken);
            Account account = accounts.findById(oldToken.userId()).orElseThrow(AuthService::invalidRefreshToken);
            requireActive(account);
            if (!refreshTokens.revokeIfUsable(refreshToken, now)) {
                throw invalidRefreshToken();
            }
            return issueSession(account);
        });
    }

    @Override
    public void signOut(String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            transactions.required(() -> {
                refreshTokens.revoke(refreshToken);
                return null;
            });
        }
    }

    private AuthResponse issueSession(Account account) {
        String accessToken = tokenIssuer.issueAccessToken(account);
        RefreshToken refreshToken = refreshTokens.save(tokenIssuer.issueRefreshToken(account));
        return AuthResponse.from(account, accessToken, refreshToken.token());
    }

    private static void requireActive(Account account) {
        if (!account.active()) {
            throw new AuthException(AuthError.ACCOUNT_DISABLED, "Tài khoản đã bị vô hiệu hóa.");
        }
    }

    private static AuthException invalidRefreshToken() {
        return new AuthException(AuthError.REFRESH_FAILED, "Refresh token không hợp lệ, đã hết hạn hoặc đã bị thu hồi.");
    }
}
