package com.fianceapp.api.auth.presentation.cookie;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

@Component
public class AuthCookies {
    private static final String REFRESH_PATH = "/api/auth";
    private static final String LEGACY_REFRESH_PATH = "/api/auth/refreshtoken";
    private final String accessName;
    private final String refreshName;
    private final long accessSeconds;
    private final long refreshSeconds;
    private final boolean secure;

    public AuthCookies(@Value("${finance.app.AccessCookieName}") String accessName,
                       @Value("${finance.app.RefreshCookieName}") String refreshName,
                       @Value("${finance.app.AccessTokenExpirationSeconds}") int accessSeconds,
                       @Value("${finance.app.RefreshTokenExpirationDays}") int refreshDays,
                       @Value("${finance.app.CookieSecure:false}") boolean secure) {
        this.accessName = accessName;
        this.refreshName = refreshName;
        this.accessSeconds = accessSeconds;
        this.refreshSeconds = refreshDays * 86400L;
        this.secure = secure;
    }

    public ResponseCookie access(String token) {
        return cookie(accessName, token, "/", accessSeconds);
    }

    public ResponseCookie refresh(String token) {
        return cookie(refreshName, token, REFRESH_PATH, refreshSeconds);
    }

    public ResponseCookie clearAccess() {
        return cookie(accessName, "", "/", 0);
    }

    public ResponseCookie clearRefresh() {
        return cookie(refreshName, "", REFRESH_PATH, 0);
    }

    public ResponseCookie clearLegacyRefresh() {
        return cookie(refreshName, "", LEGACY_REFRESH_PATH, 0);
    }

    public String readAccessToken(HttpServletRequest request) {
        return read(request, accessName);
    }

    public String readRefreshToken(HttpServletRequest request) {
        return read(request, refreshName);
    }

    private String read(HttpServletRequest request, String name) {
        Cookie cookie = WebUtils.getCookie(request, name);
        return cookie == null ? null : cookie.getValue();
    }

    private ResponseCookie cookie(String name, String value, String path, long maxAge) {
        return ResponseCookie.from(name, value).httpOnly(true).secure(secure)
                .sameSite("Lax").path(path).maxAge(maxAge).build();
    }
}
