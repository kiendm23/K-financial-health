package com.fianceapp.api.auth.application.security;

import com.fianceapp.api.auth.domain.model.Account;
import com.fianceapp.api.auth.domain.model.RefreshToken;

public interface TokenIssuer {
    String issueAccessToken(Account account);
    RefreshToken issueRefreshToken(Account account);
}
