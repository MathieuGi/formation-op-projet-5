package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.dto.requests.UserRequest;
import com.openclassrooms.mdd.dto.responses.AuthResponse;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.UserRepository;
import com.openclassrooms.mdd.security.config.JwtService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("UserControllerIT")
@DisplayName("User controller (integration)")
@WithMockUser(username = "username")
class UserControllerIT extends AbstractIntegrationTest {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    private User currentUser;

    @BeforeEach
    void saveAuthenticatedUser() {
        currentUser = userRepository.save(
                new User("username", "email@test.fr", passwordEncoder.encode("Password1!"))
        );
    }

    @Nested
    @Tag("UserUpdate")
    @DisplayName("Update current user")
    class UserUpdate {
        @Test
        @DisplayName("Update should change the profile and encode the new password")
        void updateMe_shouldPersistUpdatedUser() throws Exception {
            UserRequest request = new UserRequest("new-user", "new@test.fr", "NewPassword1!");

            MvcResult result = putJson("/api/user", request)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andReturn();

            AuthResponse response = objectMapper.readValue(
                    result.getResponse().getContentAsString(),
                    AuthResponse.class
            );
            assertThat(jwtService.extractUsername(response.token())).isEqualTo("new-user");

            entityManager.flush();
            entityManager.clear();
            User updatedUser = userRepository.findById(currentUser.getId()).orElseThrow();

            assertThat(updatedUser.getUsername()).isEqualTo("new-user");
            assertThat(updatedUser.getEmail()).isEqualTo("new@test.fr");
            assertThat(passwordEncoder.matches("NewPassword1!", updatedUser.getPassword())).isTrue();
        }

        @Test
        @DisplayName("Update should preserve the password when it is blank")
        void updateMe_shouldPreservePassword_whenPasswordIsBlank() throws Exception {
            UserRequest request = new UserRequest("new-user", "new@test.fr", " ");

            putJson("/api/user", request)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty());

            entityManager.flush();
            entityManager.clear();
            User updatedUser = userRepository.findById(currentUser.getId()).orElseThrow();

            assertThat(passwordEncoder.matches("Password1!", updatedUser.getPassword())).isTrue();
        }

        @Test
        @DisplayName("Update should return conflict when the email belongs to another user")
        void updateMe_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
            userRepository.save(new User("other-user", "other@test.fr", "encoded-password"));
            UserRequest request = new UserRequest("username", "other@test.fr", "NewPassword1!");

            putJson("/api/user", request)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("ENTITY_EXISTS"))
                    .andExpect(jsonPath("$.message").value("This email already exists"));
        }

        @Test
        @DisplayName("Update should reject an invalid request")
        void updateMe_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
            UserRequest request = new UserRequest("username", "invalid-email", "NewPassword1!");

            putJson("/api/user", request)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("Update should reject an invalid non-blank password")
        void updateMe_shouldReturnBadRequest_whenPasswordIsInvalid() throws Exception {
            UserRequest request = new UserRequest("username", "email@test.fr", "weak");

            putJson("/api/user", request)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }
    }
}
