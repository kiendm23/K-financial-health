package com.fianceapp.api.auth.infrastructure.security;

import com.fianceapp.api.auth.application.security.TokenIssuer;
import com.fianceapp.api.auth.domain.model.Account;
import com.fianceapp.api.auth.domain.model.RefreshToken;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenIssuer implements TokenIssuer {
    private final SecretKey key;
    private final int accessExpirationSeconds;
    private final int refreshExpirationDays;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public JwtTokenIssuer(@Value("${finance.app.SecretKey}") String secret,
                          @Value("${finance.app.AccessTokenExpirationSeconds}") int accessExpirationSeconds,
                          @Value("${finance.app.RefreshTokenExpirationDays}") int refreshExpirationDays,
                          Clock clock) {
        if (accessExpirationSeconds <= 0 || refreshExpirationDays <= 0) {
            throw new IllegalArgumentException("Thời hạn token phải lớn hơn 0.");
        }
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessExpirationSeconds = accessExpirationSeconds;
        this.refreshExpirationDays = refreshExpirationDays;
        this.clock = clock;
    }

    @Override
    public String issueAccessToken(Account account) {
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(account.id().toString())
                .claim("id", account.id())
                .claim("role", account.role())
                .claim("token_use", "access")
                .issuedAt(Date.from(clock.instant()))
                .expiration(Date.from(clock.instant().plusSeconds(accessExpirationSeconds)))
                .signWith(key)
                .compact();
    }

    @Override
    public RefreshToken issueRefreshToken(Account account) {
        byte[] bytes = new byte[64];
        random.nextBytes(bytes);
        String value = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new RefreshToken(null, account.id(), value,
                LocalDateTime.now(clock).plusDays(refreshExpirationDays), false);
    }

    public Long readAccountId(String accessToken) {
        String subject = Jwts.parser().verifyWith(key)
                .require("token_use", "access")
                .clock(() -> Date.from(clock.instant()))
                .build().parseSignedClaims(accessToken).getPayload().getSubject();
        return Long.valueOf(subject);
    }
}
