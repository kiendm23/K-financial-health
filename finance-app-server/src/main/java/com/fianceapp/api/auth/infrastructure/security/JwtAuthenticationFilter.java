package com.fianceapp.api.auth.infrastructure.security;

import com.fianceapp.api.auth.application.gateway.AccountGateway;
import com.fianceapp.api.common.security.AuthenticatedUser;
import com.fianceapp.api.auth.domain.model.Account;
import com.fianceapp.api.auth.presentation.cookie.AuthCookies;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenIssuer tokens;
    private final AccountGateway accounts;
    private final AuthCookies cookies;

    public JwtAuthenticationFilter(JwtTokenIssuer tokens, AccountGateway accounts, AuthCookies cookies) {
        this.tokens = tokens;
        this.accounts = accounts;
        this.cookies = cookies;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        String token = header != null && header.startsWith("Bearer ")
                ? header.substring(7) : cookies.readAccessToken(request);
        if (token != null && !token.isBlank()) {
            try {
                accounts.findById(tokens.readAccountId(token)).filter(Account::active).ifPresent(account -> {
                    AuthenticatedUser principal = new AuthenticatedUser(account.id(), account.username());
                    var authentication = new UsernamePasswordAuthenticationToken(principal, null,
                            List.of(new SimpleGrantedAuthority(account.role())));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                });
            } catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
