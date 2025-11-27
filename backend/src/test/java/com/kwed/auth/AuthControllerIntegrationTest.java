package com.kwed.auth;

import com.kwed.user.User;
import com.kwed.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String correctPassword = "password123";
    private User testUser;

    @BeforeEach
    void setUp() {
        // Create a test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("user@test.com");
        testUser.setPhone("+1234567890");
        testUser.setPasswordHash(passwordEncoder.encode(correctPassword));
        testUser.setRole("USER");
        
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));
        when(userRepository.findByEmail("nonexistent@test.com")).thenReturn(Optional.empty());
    }

    @Test
    void login_Success() throws Exception {
        // Before: H2 in-memory database with user seeded (email: "user@test.com", password: "password123")
        String requestBody = """
                {
                    "email": "user@test.com",
                    "password": "password123"
                }
                """;

        // Action: POST to /api/auth/login with correct credentials
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                // Intended Outcome:
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void login_InvalidCredentials_WrongPassword() throws Exception {
        // Before: H2 in-memory database with user seeded
        String requestBody = """
                {
                    "email": "user@test.com",
                    "password": "wrongPassword"
                }
                """;

        // Action: POST to /api/auth/login with wrong password
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                // Intended Outcome: Status 400, error message indicating invalid credentials
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid password"));
    }

    @Test
    void login_InvalidCredentials_UserNotFound() throws Exception {
        // Before: H2 in-memory database with user seeded
        String requestBody = """
                {
                    "email": "nonexistent@test.com",
                    "password": "password123"
                }
                """;

        // Action: POST to /api/auth/login with non-existent email
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                // Intended Outcome: Status 400, error message indicating invalid credentials
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid email"));
    }

    @Test
    void login_InvalidRequest_MissingFields() throws Exception {
        // Before: H2 in-memory database ready
        String requestBody = """
                {
                    "email": "user@test.com"
                }
                """;

        // Action: POST to /api/auth/login with missing password field
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                // Intended Outcome: Status 400 (validation error)
                .andExpect(status().isBadRequest());
    }
}

