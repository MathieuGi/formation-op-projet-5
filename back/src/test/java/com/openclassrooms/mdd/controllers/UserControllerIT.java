package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.dto.requests.UserRequest;
import com.openclassrooms.mdd.dto.responses.AuthResponse;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.UserRepository;
import com.openclassrooms.mdd.security.config.JwtService;
import jakarta.persistence.EntityManager;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("UserControllerIT")
@DisplayName("User controller (integration)")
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

    @Autowired
    private MockMvc mockMvc;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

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
        @WithMockUser(username = "username")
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
        @WithMockUser(username = "username")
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
        @WithMockUser(username = "username")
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
        @WithMockUser(username = "username")
        @DisplayName("Update should reject an invalid request")
        void updateMe_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
            UserRequest request = new UserRequest("username", "invalid-email", "NewPassword1!");

            putJson("/api/user", request)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        @WithMockUser(username = "username")
        @DisplayName("Update should reject an invalid non-blank password")
        void updateMe_shouldReturnBadRequest_whenPasswordIsInvalid() throws Exception {
            UserRequest request = new UserRequest("username", "email@test.fr", "weak");

            putJson("/api/user", request)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }
    }

    @Nested
    @Tag("UserMe")
    @DisplayName("Current user information")
    class UserMe {
        @Test
        @WithMockUser(username = "username")
        @DisplayName("me should return logged user information")
        void me_shouldReturnLoggedUserInformation() throws Exception {
            getJson("/api/user")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(currentUser.getUsername()))
                    .andExpect(jsonPath("$.email").value(currentUser.getEmail()));
        }

        @Test
        @WithMockUser(username = "username")
        @DisplayName("me should not return password")
        void me_shouldNotReturnPassword() throws Exception {
            getJson("/api/user")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        @DisplayName("me should reject an expired token")
        void me_shouldReturnUnauthorized_whenTokenIsExpired() throws Exception {
            getUser(createExpiredToken(currentUser.getUsername()))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("INVALID_TOKEN"))
                    .andExpect(jsonPath("$.message").value("Token expired"));
        }

        @Test
        @DisplayName("me should reject a token when its user no longer exists")
        void me_shouldReturnUnauthorized_whenTokenUserDoesNotExist() throws Exception {
            String token = jwtService.generateToken(currentUser);
            userRepository.delete(currentUser);
            entityManager.flush();

            getUser(token)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("INVALID_TOKEN"))
                    .andExpect(jsonPath("$.message").value("Invalid token"));
        }
    }

    private ResultActions getUser(String token) throws Exception {
        return mockMvc.perform(get("/api/user")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON));
    }

    private String createExpiredToken(String username) {
        SecretKey signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        Date now = new Date();

        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(now.getTime() - 120_000))
                .expiration(new Date(now.getTime() - 60_000))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }
}
