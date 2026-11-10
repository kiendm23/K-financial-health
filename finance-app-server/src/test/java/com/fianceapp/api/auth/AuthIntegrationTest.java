package com.fianceapp.api.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fianceapp.api.auth.application.exception.AuthError;
import com.fianceapp.api.auth.application.exception.AuthException;
import com.fianceapp.api.auth.application.gateway.AccountGateway;
import com.fianceapp.api.auth.application.repository.RefreshTokenRepository;
import com.fianceapp.api.auth.application.security.PasswordHasher;
import com.fianceapp.api.auth.application.security.TokenIssuer;
import com.fianceapp.api.auth.application.service.AuthService;
import com.fianceapp.api.common.application.transaction.TransactionRunner;
import com.fianceapp.api.auth.application.usecase.RefreshTokenUseCase;
import com.fianceapp.api.auth.domain.model.Account;
import com.fianceapp.api.user.domain.model.User;
import com.fianceapp.api.support.ApiIntegrationTestSupport;
import com.fianceapp.api.auth.domain.model.RefreshToken;
import com.fianceapp.api.user.domain.model.Role;
import com.fianceapp.api.user.infrastructure.persistence.entity.UserJpaEntity;
import com.fianceapp.api.auth.infrastructure.persistence.entity.UserTokenJpaEntity;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthIntegrationTest extends ApiIntegrationTestSupport {
    @Autowired RefreshTokenUseCase refreshUseCase;
    @Autowired AccountGateway accounts;
    @Autowired RefreshTokenRepository refreshTokens;
    @Autowired PasswordHasher passwords;
    @Autowired TransactionRunner transactions;
    @Autowired Clock clock;

    @Test
    void signUpPersistsHashedPasswordAndSetsBothCookiesWithoutAcceptingRequestedRole() throws Exception {
        MvcResult result = signUp(EMAIL, PHONE);
        JsonNode data = body(result);
        assertThat(data.has("data")).isFalse();
        assertThat(data.has("status")).isFalse();
        assertThat(data.has("code")).isFalse();
        assertThat(data.has("message")).isFalse();
        assertThat(data.has("passwordHash")).isFalse();
        User account = users.findById(data.path("userId").asLong()).orElseThrow().toDomain();
        assertThat(account.passwordHash()).startsWith("$2").isNotEqualTo(PASSWORD);
        assertThat(account.role()).isEqualTo(Role.ROLE_USER);
        assertThat(account.active()).isTrue();
        assertThat(tokens.findByTokenAndTokenType(data.path("refreshToken").asText(), REFRESH)).isPresent();
        assertThat(result.getResponse().getHeader(HttpHeaders.AUTHORIZATION))
                .isEqualTo("Bearer " + data.path("accessToken").asText());
        assertThat(result.getResponse().getHeaders(HttpHeaders.SET_COOKIE)).anySatisfy(cookie ->
                assertThat(cookie).startsWith("finance-access-cookie=").contains("Path=/", "HttpOnly", "SameSite=Lax"));
        assertThat(result.getResponse().getHeaders(HttpHeaders.SET_COOKIE)).anySatisfy(cookie ->
                assertThat(cookie).startsWith("finance-refresh-cookie=" + data.path("refreshToken").asText())
                        .contains("Path=/api/auth;", "HttpOnly"));
        assertThat(result.getResponse().getHeaders(HttpHeaders.SET_COOKIE)).anySatisfy(cookie ->
                assertThat(cookie).contains("Path=/api/auth/refreshtoken", "Max-Age=0"));
    }

    @Test
    void signInSupportsBothEmailAndPhoneAndChecksThePassword() throws Exception {
        signUp(EMAIL, PHONE);
        for (String username : new String[]{EMAIL, PHONE}) {
            mvc.perform(post("/api/auth/signin").contentType(MediaType.APPLICATION_JSON)
                            .content(mapper.writeValueAsString(Map.of("username", username, "password", PASSWORD))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("role").value("ROLE_USER"));
        }
        mvc.perform(post("/api/auth/signin").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", EMAIL, "password", "wrong"))))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("code").value("BAD_CREDENTIALS"));
        assertThat(tokens.count()).isEqualTo(3);
    }

    @Test
    void blankSignInAndMalformedJsonReturnBadRequest() throws Exception {
        mvc.perform(post("/api/auth/signin").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("message").isString()).andExpect(jsonPath("data").doesNotExist())
                .andExpect(jsonPath("status").doesNotExist());
        mvc.perform(post("/api/auth/signin").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("code").value("INVALID_REQUEST"));
    }

    @Test
    void duplicateEmailAndPhoneReturnConflict() throws Exception {
        signUp(EMAIL, PHONE);
        mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpJson(EMAIL, "0987654321")))
                .andExpect(status().isConflict()).andExpect(jsonPath("code").value("EXISTED_EMAIL"));
        mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpJson("other@example.com", PHONE)))
                .andExpect(status().isConflict()).andExpect(jsonPath("code").value("EXISTED_PHONE_NUMBER"));
        assertThat(users.count()).isEqualTo(1);
        assertThat(tokens.count()).isEqualTo(1);
    }

    @Test
    void registrationWithoutEmailCanSignInUsingPhone() throws Exception {
        mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName":"Kien Nguyen","phoneNumber":"0912345678","password":"Password123!"}
                        """))
                .andExpect(status().isCreated()).andExpect(jsonPath("username").value(PHONE));
        mvc.perform(post("/api/auth/signin").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", PHONE, "password", PASSWORD))))
                .andExpect(status().isOk());
    }





    @Test
    void refreshRotatesTokensAndRejectsReuse() throws Exception {
        Session initial = session(signUp(EMAIL, PHONE));
        Session rotated = session(mvc.perform(post("/api/auth/refreshtoken").cookie(refreshCookie(initial.refresh())))
                .andExpect(status().isOk()).andReturn());
        assertThat(rotated.refresh()).isNotEqualTo(initial.refresh());
        assertThat(rotated.access()).isNotEqualTo(initial.access());
        assertThat(tokens.findByTokenAndTokenType(initial.refresh(), REFRESH).orElseThrow().getIsRevoked()).isTrue();
        mvc.perform(post("/api/auth/refreshtoken").cookie(refreshCookie(initial.refresh())))
                .andExpect(status().isForbidden()).andExpect(jsonPath("code").value("REFRESH_FAILED"));
        mvc.perform(get("/api/users/me").cookie(accessCookie(rotated.access()))).andExpect(status().isOk());
    }

    @Test
    void missingUnknownAndExpiredRefreshTokensAreRejected() throws Exception {
        mvc.perform(post("/api/auth/refreshtoken")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("code").value("TOKEN_MISSING"));
        mvc.perform(post("/api/auth/refreshtoken").cookie(refreshCookie("unknown")))
                .andExpect(status().isForbidden());
        Session session = session(signUp(EMAIL, PHONE));
        RefreshToken old = tokens.findByTokenAndTokenType(session.refresh(), REFRESH).orElseThrow().toDomain();
        tokens.saveAndFlush(UserTokenJpaEntity.from(new RefreshToken(old.id(), old.userId(), old.token(),
                LocalDateTime.now().minusSeconds(1), false)));
        mvc.perform(post("/api/auth/refreshtoken").cookie(refreshCookie(session.refresh())))
                .andExpect(status().isForbidden());
        assertThat(tokens.count()).isEqualTo(1);
    }

    @Test
    void refreshTokenCannotAuthenticateProtectedApi() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + session.refresh()))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").cookie(accessCookie(session.refresh())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredAndTamperedAccessTokensAreRejected() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        String expired = Jwts.builder().subject(session.userId().toString()).claim("token_use", "access")
                .expiration(Date.from(Instant.now().minusSeconds(60))).signWith(testKey()).compact();
        mvc.perform(get("/api/users/me").cookie(accessCookie(expired))).andExpect(status().isUnauthorized());
        String tampered = session.access().substring(0, session.access().lastIndexOf('.') + 1) + "A".repeat(43);
        mvc.perform(get("/api/users/me").cookie(accessCookie(tampered))).andExpect(status().isUnauthorized());
    }

    @Test
    void legacyJwtCanOnlyBeUsedAsStoredRefreshToken() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        String legacy = Jwts.builder().subject(EMAIL).claim("id", session.userId())
                .expiration(Date.from(Instant.now().plusSeconds(3600))).signWith(testKey()).compact();
        tokens.saveAndFlush(UserTokenJpaEntity.from(new RefreshToken(null, session.userId(), legacy,
                LocalDateTime.now().plusHours(1), false)));
        mvc.perform(get("/api/users/me").cookie(accessCookie(legacy))).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/refreshtoken").cookie(refreshCookie(legacy))).andExpect(status().isOk());
    }

    @Test
    void disabledAccountsCannotSignInRefreshOrUseExistingAccessToken() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        User old = users.findById(session.userId()).orElseThrow().toDomain();
        users.saveAndFlush(UserJpaEntity.from(new User(old.id(), old.email(), old.phoneNumber(), old.passwordHash(),
                old.fullName(), old.role(), false, old.avatarUrl(), old.createdAt(), old.updatedAt())));
        mvc.perform(post("/api/auth/signin").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", EMAIL, "password", PASSWORD))))
                .andExpect(status().isForbidden()).andExpect(jsonPath("code").value("ACCOUNT_DISABLED"));
        mvc.perform(post("/api/auth/refreshtoken").cookie(refreshCookie(session.refresh())))
                .andExpect(status().isForbidden()).andExpect(jsonPath("code").value("ACCOUNT_DISABLED"));
        mvc.perform(get("/api/users/me").cookie(accessCookie(session.access())))
                .andExpect(status().isUnauthorized());
        assertThat(tokens.count()).isEqualTo(1);
    }

    @Test
    void signOutRevokesCookieTokenAndClearsCurrentAndLegacyCookies() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        MvcResult result = mvc.perform(post("/api/auth/signout").cookie(refreshCookie(session.refresh())))
                .andExpect(status().isNoContent()).andExpect(content().string("" )).andReturn();
        assertThat(result.getResponse().getHeaders(HttpHeaders.SET_COOKIE)).hasSize(3)
                .allSatisfy(cookie -> assertThat(cookie).contains("Max-Age=0"));
        mvc.perform(post("/api/auth/refreshtoken").cookie(refreshCookie(session.refresh())))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/signout")).andExpect(status().isNoContent());
    }



    @Test
    void concurrentRefreshRequestsProduceOnlyOneNewSession() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        CountDownLatch start = new CountDownLatch(1);
        Callable<Boolean> attempt = () -> {
            if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timed out");
            try {
                refreshUseCase.refresh(session.refresh());
                return true;
            } catch (AuthException exception) {
                assertThat(exception.getError()).isEqualTo(AuthError.REFRESH_FAILED);
                return false;
            }
        };
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(attempt);
            var second = executor.submit(attempt);
            start.countDown();
            assertThat(new boolean[]{first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(true, false);
        }
        assertThat(tokens.count()).isEqualTo(2);
        assertThat(tokens.findAll().stream().filter(token -> Boolean.FALSE.equals(token.getIsRevoked())).count())
                .isEqualTo(1);
    }

    @Test
    void failedTokenIssuanceRollsBackRegistration() {
        AuthService failing = failingTokenService();
        assertThatThrownBy(() -> failing.signUp(new com.fianceapp.api.auth.application.model.SignUpRequest(
                "Kien Nguyen", EMAIL, PHONE, PASSWORD))).isInstanceOf(IllegalStateException.class);
        assertThat(users.count()).isZero();
        assertThat(tokens.count()).isZero();
    }

    @Test
    void failedTokenIssuanceRollsBackRefreshRevocation() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        assertThatThrownBy(() -> failingTokenService().refresh(session.refresh()))
                .isInstanceOf(IllegalStateException.class);
        assertThat(tokens.findByTokenAndTokenType(session.refresh(), REFRESH).orElseThrow().getIsRevoked()).isFalse();
        assertThat(tokens.count()).isEqualTo(1);
        refreshUseCase.refresh(session.refresh());
        assertThat(tokens.count()).isEqualTo(2);
    }

    private AuthService failingTokenService() {
        TokenIssuer failingIssuer = new TokenIssuer() {
            @Override
            public String issueAccessToken(Account account) {
                throw new IllegalStateException("Simulated token issuer failure");
            }

            @Override
            public RefreshToken issueRefreshToken(Account account) {
                throw new IllegalStateException("Simulated token issuer failure");
            }
        };
        return new AuthService(accounts, refreshTokens, passwords, failingIssuer, transactions, clock);
    }

    private static javax.crypto.SecretKey testKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="));
    }

}
