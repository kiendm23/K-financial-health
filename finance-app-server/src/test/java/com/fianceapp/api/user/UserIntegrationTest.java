package com.fianceapp.api.user;

import com.fianceapp.api.support.ApiIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserIntegrationTest extends ApiIntegrationTestSupport {
    @Test
    void profileRequiresAuthenticationAndReturnsDirectDto() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("code").value("UNAUTHORIZED"));
        Session session = session(signUp(EMAIL, PHONE));
        mvc.perform(patch("/api/users/me").cookie(accessCookie(session.access()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"New Name\",\"avatarUrl\":\"https://example.com/avatar.png\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("fullName").value("New Name"))
                .andExpect(jsonPath("avatarUrl").value("https://example.com/avatar.png"));
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + session.access()))
                .andExpect(status().isOk()).andExpect(jsonPath("isActive").value(true))
                .andExpect(jsonPath("avatarUrl").value("https://example.com/avatar.png"))
                .andExpect(jsonPath("fullName").value("New Name"));
    }

    @Test
    void blankProfileNameIsRejectedWithoutChangingProfile() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        mvc.perform(patch("/api/users/me").cookie(accessCookie(session.access()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"   \"}"))
                .andExpect(status().isBadRequest());
        assertThat(users.findById(session.userId()).orElseThrow().getFullName()).isEqualTo("Kien Nguyen");
    }

    @Test
    void corsAllowsProfilePatchFromConfiguredFrontend() throws Exception {
        mvc.perform(options("/api/users/me").header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
    }

    @Test
    void profileReturnsOnlyPublicFieldsWithoutWrapper() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        mvc.perform(get("/api/users/me").cookie(accessCookie(session.access())))
                .andExpect(status().isOk()).andExpect(jsonPath("userId").value(session.userId()))
                .andExpect(jsonPath("email").value(EMAIL)).andExpect(jsonPath("role").value("ROLE_USER"))
                .andExpect(jsonPath("data").doesNotExist()).andExpect(jsonPath("status").doesNotExist())
                .andExpect(jsonPath("code").doesNotExist()).andExpect(jsonPath("message").doesNotExist())
                .andExpect(jsonPath("passwordHash").doesNotExist()).andExpect(jsonPath("password").doesNotExist());
    }

    @Test
    void partialUpdatePreservesNameAndRejectsOversizedAvatar() throws Exception {
        Session session = session(signUp(EMAIL, PHONE));
        mvc.perform(patch("/api/users/me").cookie(accessCookie(session.access()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"avatarUrl\":\"https://example.com/me.png\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("fullName").value("Kien Nguyen"));
        mvc.perform(patch("/api/users/me").cookie(accessCookie(session.access()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("avatarUrl", "a".repeat(256)))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("code").value("VALIDATION_ERROR"));
        assertThat(users.findById(session.userId()).orElseThrow().getAvatarUrl())
                .isEqualTo("https://example.com/me.png");
    }

    @Test
    void profileUpdateUsesCurrentUserAndPreservesOtherUsersAndCredentials() throws Exception {
        Session first = session(signUp(EMAIL, PHONE));
        Session second = session(signUp("other@example.com", "0987654321"));
        String originalHash = users.findById(first.userId()).orElseThrow().getPasswordHash();
        mvc.perform(patch("/api/users/me").cookie(accessCookie(first.access()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"Updated User\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("userId").value(first.userId()));
        mvc.perform(get("/api/users/me").cookie(accessCookie(second.access())))
                .andExpect(status().isOk()).andExpect(jsonPath("userId").value(second.userId()))
                .andExpect(jsonPath("fullName").value("Kien Nguyen"));
        assertThat(users.findById(first.userId()).orElseThrow().getPasswordHash()).isEqualTo(originalHash);
    }
}
