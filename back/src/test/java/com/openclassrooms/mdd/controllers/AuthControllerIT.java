package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.dto.requests.LoginRequest;
import com.openclassrooms.mdd.dto.requests.RegisterRequest;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("AuthControllerIT")
@DisplayName("Auth controller (integration)")
class AuthControllerIT extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Nested
    @Tag("AuthRegister")
    @DisplayName("Register")
    class Register {
        @Test
        @DisplayName("Register should create a user and return a token")
        void register_shouldCreateUserAndReturnToken() throws Exception {
            RegisterRequest request = new RegisterRequest();
            request.setUsername("username");
            request.setEmail("email@test.fr");
            request.setPassword("Password1!");

            postJson("/api/auth/register", request)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").exists());

            User savedUser = userRepository.findByUsername("username").orElseThrow();
            assertThat(passwordEncoder.matches("Password1!", savedUser.getPassword())).isTrue();
        }

        @Test
        @DisplayName("Register should return conflict when email already exists")
        void register_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
            RegisterRequest request = new RegisterRequest();
            request.setUsername("username");
            request.setEmail("email@test.fr");
            request.setPassword("Password1!");
            postJson("/api/auth/register", request).andExpect(status().isOk());

            RegisterRequest duplicateRequest = new RegisterRequest();
            duplicateRequest.setUsername("otherUser");
            duplicateRequest.setEmail("email@test.fr");
            duplicateRequest.setPassword("Password1!");

            postJson("/api/auth/register", duplicateRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("EMAIL_EXISTS"))
                    .andExpect(jsonPath("$.message").value("This email already exists"));
        }

        @Test
        @DisplayName("Register should reject an invalid request")
        void register_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
            RegisterRequest request = new RegisterRequest();
            request.setUsername("username");
            request.setEmail("invalid-email");
            request.setPassword("Password1!");

            postJson("/api/auth/register", request)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }
    }

    @Nested
    @Tag("AuthLogin")
    @DisplayName("Login")
    class Login {
        @Test
        @DisplayName("Login should accept the user's email and return a token")
        void login_shouldReturnToken_whenCredentialsAreValid() throws Exception {
            RegisterRequest registerRequest = new RegisterRequest();
            registerRequest.setUsername("username");
            registerRequest.setEmail("email@test.fr");
            registerRequest.setPassword("Password1!");
            postJson("/api/auth/register", registerRequest).andExpect(status().isOk());

            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setIdentifier("email@test.fr");
            loginRequest.setPassword("Password1!");

            postJson("/api/auth/login", loginRequest)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").exists());
        }

        @Test
        @DisplayName("Login should accept the user's username")
        void login_shouldAcceptUsername() throws Exception {
            RegisterRequest registerRequest = new RegisterRequest();
            registerRequest.setUsername("username");
            registerRequest.setEmail("email@test.fr");
            registerRequest.setPassword("Password1!");
            postJson("/api/auth/register", registerRequest).andExpect(status().isOk());

            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setIdentifier("username");
            loginRequest.setPassword("Password1!");

            postJson("/api/auth/login", loginRequest)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").exists());
        }

        @Test
        @DisplayName("Login should return unauthorized when password is incorrect")
        void login_shouldReturnUnauthorized_whenPasswordIsIncorrect() throws Exception {
            RegisterRequest registerRequest = new RegisterRequest();
            registerRequest.setUsername("username");
            registerRequest.setEmail("email@test.fr");
            registerRequest.setPassword("Password1!");
            postJson("/api/auth/register", registerRequest).andExpect(status().isOk());

            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setIdentifier("email@test.fr");
            loginRequest.setPassword("WrongPassword1!");

            postJson("/api/auth/login", loginRequest)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                    .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
        }
    }
}
