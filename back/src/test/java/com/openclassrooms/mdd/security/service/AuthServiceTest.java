package com.openclassrooms.mdd.security.service;

import com.openclassrooms.mdd.dto.requests.LoginRequest;
import com.openclassrooms.mdd.dto.requests.RegisterRequest;
import com.openclassrooms.mdd.dto.responses.AuthResponse;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.security.config.JwtService;
import com.openclassrooms.mdd.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@Tag("AuthServiceTest")
@DisplayName("Auth service")
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserService userService;

    @Mock
    private JwtService jwtService;

    @Mock
    AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;


    @Nested
    @Tag("RegisterTests")
    @DisplayName("Test register")
    class Register {
        @Test
        @DisplayName("Register should save the user with the encoded password")
        void register_shouldCallSaveWithRegisterRequestAndEncodedPassword() {
            RegisterRequest registerRequest = new RegisterRequest();
            registerRequest.setEmail("email@test.fr");
            registerRequest.setUsername("username");
            registerRequest.setPassword("password");

            User savedUser = new User(
                    registerRequest.getUsername(),
                    registerRequest.getEmail(),
                    "encoded-password");

            when(passwordEncoder.encode("password")).thenReturn("encoded-password");
            when(userService.save(registerRequest, "encoded-password")).thenReturn(savedUser);
            when(jwtService.generateToken(savedUser)).thenReturn("token");

            authService.register(registerRequest);

            verify(passwordEncoder, times(1)).encode("password");
            verify(userService, times(1)).save(registerRequest, "encoded-password");
        }

        @Test
        @DisplayName("Register should return an authentication response with a token")
        void register_shouldReturnAuthenticationResponse() {
            RegisterRequest request = new RegisterRequest();
            when(passwordEncoder.encode(any())).thenReturn(null);
            when(userService.save(any(), any())).thenReturn(null);
            when(jwtService.generateToken(any())).thenReturn("token");

            AuthResponse response = authService.register(request);

            assertThat(response).isEqualTo(new AuthResponse("token"));
        }
    }

    @Nested
    @Tag("LoginTests")
    @DisplayName("Test login")
    class Login {
        private static final String USERNAME = "email@test.fr";
        private static final String PASSWORD = "password";

        private LoginRequest loginRequest() {
            LoginRequest request = new LoginRequest();
            request.setIdentifier(USERNAME);
            request.setPassword(PASSWORD);
            return request;
        }

        @Test
        @DisplayName("Login should return a AuthResponse with token")
        void login_shouldReturnsAuthenticationResponse() {
            Authentication authentication = mock(Authentication.class);

            User user = new User();
            user.setUsername("username");
            LoginRequest request = loginRequest();

            when(userService.loadUserByUsernameOrEmail(request.getIdentifier())).thenReturn(user);
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtService.generateToken(user)).thenReturn("token");

            AuthResponse response = authService.login(request);

            assertThat(response).isEqualTo(new AuthResponse("token"));
        }


        @Test
        @DisplayName("Login should propagate the BadCredentialsException and not generate any token when the " +
                "credentials are invalid")
        void login_shouldThrowBadCredentials_WhenInvalidCredentials() {
            User user = new User();
            user.setUsername("username");

            when(userService.loadUserByUsernameOrEmail(any())).thenReturn(user);
            when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));
            assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest()));

            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
            verify(jwtService, never()).generateToken(any());
        }
    }


}
