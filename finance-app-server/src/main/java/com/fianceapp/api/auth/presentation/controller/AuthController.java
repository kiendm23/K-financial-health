package com.fianceapp.api.auth.presentation.controller;

import com.fianceapp.api.auth.application.model.AuthResponse;
import com.fianceapp.api.auth.application.model.SignInRequest;
import com.fianceapp.api.auth.application.model.SignUpRequest;
import com.fianceapp.api.auth.application.usecase.RefreshTokenUseCase;
import com.fianceapp.api.auth.application.usecase.SignInUseCase;
import com.fianceapp.api.auth.application.usecase.SignOutUseCase;
import com.fianceapp.api.auth.application.usecase.SignUpUseCase;
import com.fianceapp.api.auth.presentation.cookie.AuthCookies;
import com.fianceapp.api.auth.presentation.dto.SignInHttpRequest;
import com.fianceapp.api.auth.presentation.dto.SignUpHttpRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final SignInUseCase signIn;
    private final SignUpUseCase signUp;
    private final RefreshTokenUseCase refresh;
    private final SignOutUseCase signOut;
    private final AuthCookies cookies;

    public AuthController(SignInUseCase signIn, SignUpUseCase signUp, RefreshTokenUseCase refresh,
                          SignOutUseCase signOut, AuthCookies cookies) {
        this.signIn = signIn;
        this.signUp = signUp;
        this.refresh = refresh;
        this.signOut = signOut;
        this.cookies = cookies;
    }

    @Operation(summary = "Đăng ký tài khoản")
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signUp(@Valid @RequestBody SignUpHttpRequest request) {
        AuthResponse response = signUp.signUp(new SignUpRequest(request.fullName(), request.email(),
                request.phoneNumber(), request.password()));
        return sessionResponse(201, response);
    }

    @Operation(summary = "Đăng nhập bằng email hoặc số điện thoại")
    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> signIn(@Valid @RequestBody SignInHttpRequest request) {
        AuthResponse response = signIn.signIn(new SignInRequest(request.username(), request.password()));
        return sessionResponse(200, response);
    }

    @Operation(summary = "Cấp lại cặp token và thu hồi refresh token cũ")
    @PostMapping("/refreshtoken")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest request) {
        AuthResponse response = refresh.refresh(cookies.readRefreshToken(request));
        return sessionResponse(200, response);
    }

    @PostMapping("/signout")
    public ResponseEntity<Void> signOut(HttpServletRequest request,
            @RequestParam(name = "refreshToken", required = false) String refreshToken) {
        String cookieToken = cookies.readRefreshToken(request);
        signOut.signOut(cookieToken == null ? refreshToken : cookieToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.clearAccess().toString(),
                        cookies.clearRefresh().toString(), cookies.clearLegacyRefresh().toString())
                .build();
    }

    private ResponseEntity<AuthResponse> sessionResponse(int status, AuthResponse data) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookies.access(data.accessToken()).toString(),
                        cookies.refresh(data.refreshToken()).toString(), cookies.clearLegacyRefresh().toString())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + data.accessToken())
                .body(data);
    }
}
