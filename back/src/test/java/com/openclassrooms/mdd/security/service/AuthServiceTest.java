package com.openclassrooms.mdd.security.service;

import com.openclassrooms.mdd.dto.AuthResponse;
import com.openclassrooms.mdd.dto.RegisterRequest;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.security.config.JwtService;
import com.openclassrooms.mdd.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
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

    @InjectMocks
    private AuthService authService;

    @Test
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

        AuthResponse response = authService.register(registerRequest);

        verify(passwordEncoder, times(1)).encode("password");
        verify(userService, times(1)).save(registerRequest, "encoded-password");

        assertThat(response).isEqualTo(new AuthResponse("token"));
    }

    @Test
    void login_returnsAuthenticationResponse() {
        // TODO: add assertions when login() behavior is implemented.
    }
}
