package com.fianceapp.api.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fianceapp.api.auth.infrastructure.persistence.entity.UserTokenJpaEntity;
import com.fianceapp.api.auth.infrastructure.persistence.repository.SpringDataUserTokenRepository;
import com.fianceapp.api.user.infrastructure.persistence.repository.SpringDataUserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class ApiIntegrationTestSupport {
    protected static final String EMAIL = "kien@example.com";
    protected static final String PHONE = "0912345678";
    protected static final String PASSWORD = "Password123!";
    protected static final UserTokenJpaEntity.TokenType REFRESH = UserTokenJpaEntity.TokenType.REFRESH;

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper mapper;
    @Autowired protected SpringDataUserRepository users;
    @Autowired protected SpringDataUserTokenRepository tokens;

    @BeforeEach
    protected void clearDatabase() {
        tokens.deleteAll();
        users.deleteAll();
    }

    protected MvcResult signUp(String email, String phone) throws Exception {
        return mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signUpJson(email, phone)))
                .andExpect(status().isCreated()).andReturn();
    }

    protected String signUpJson(String email, String phone) throws Exception {
        return mapper.writeValueAsString(Map.of("fullName", "Kien Nguyen", "email", email,
                "phoneNumber", phone, "password", PASSWORD, "role", "ROLE_ADMIN"));
    }

    protected JsonNode body(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString());
    }

    protected Session session(MvcResult result) throws Exception {
        JsonNode response = body(result);
        return new Session(response.path("userId").asLong(), response.path("accessToken").asText(),
                response.path("refreshToken").asText());
    }

    protected static Cookie accessCookie(String token) {
        return new Cookie("finance-access-cookie", token);
    }

    protected static Cookie refreshCookie(String token) {
        return new Cookie("finance-refresh-cookie", token);
    }

    protected record Session(Long userId, String access, String refresh) {
    }
}
