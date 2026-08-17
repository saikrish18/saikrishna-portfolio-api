package dev.saikrishna.portfolio.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.saikrishna.portfolio.api.dto.auth.LoginRequest;
import dev.saikrishna.portfolio.api.entity.Role;
import dev.saikrishna.portfolio.api.entity.User;
import dev.saikrishna.portfolio.api.repository.UserRepository;
import dev.saikrishna.portfolio.api.security.LoginRateLimiter;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs through MockMvc's in-process dispatcher (no real socket), so the @Transactional
 * wrapping this test class rolls back every DB write at the end of each test method —
 * this exercises the real Spring Security filter chain against the actual dev database
 * without leaving any residue in it.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    private static final String TEST_PASSWORD = "Test-Password-123!";
    private static final String CLIENT_IP = "127.0.0.1";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private LoginRateLimiter rateLimiter;
    @Autowired private ObjectMapper objectMapper;

    private String testEmail;

    @BeforeEach
    void setUp() {
        rateLimiter.recordSuccess(CLIENT_IP);
        testEmail = "auth-test-" + UUID.randomUUID() + "@example.com";
        var user = new User();
        user.setEmail(testEmail);
        user.setPasswordHash(passwordEncoder.encode(TEST_PASSWORD));
        user.setRole(Role.ADMIN);
        userRepository.save(user);
    }

    @Test
    void loginWithValidCredentials_returnsSignedToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest(testEmail, TEST_PASSWORD))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.expiresAt").isNotEmpty());
    }

    @Test
    void loginWithWrongPassword_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest(testEmail, "wrong-password"))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithUnknownEmail_returns401NotStackTrace() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("nobody@example.com", "whatever"))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithMalformedEmail_failsValidationBefore401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("not-an-email", "whatever"))))
            .andExpect(status().isBadRequest());
    }

    @Test
    void repeatedFailedLogins_eventuallyGetRateLimited() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new LoginRequest(testEmail, "wrong"))))
                .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest(testEmail, "wrong"))))
            .andExpect(status().isTooManyRequests());
    }

    @Test
    void adminEndpoint_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/admin/projects"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpoint_withGarbageToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/admin/projects").header("Authorization", "Bearer not-a-real-jwt"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void publicEndpoint_worksWithoutAnyToken() throws Exception {
        mockMvc.perform(get("/api/v1/projects"))
            .andExpect(status().isOk());
    }
}
