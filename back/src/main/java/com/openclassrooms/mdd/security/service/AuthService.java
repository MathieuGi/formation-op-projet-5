package com.openclassrooms.mdd.security.service;

import com.openclassrooms.mdd.dto.requests.LoginRequest;
import com.openclassrooms.mdd.dto.requests.RegisterRequest;
import com.openclassrooms.mdd.dto.responses.AuthResponse;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.security.config.JwtService;
import com.openclassrooms.mdd.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Handles user registration and authentication.
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Registers a user, encodes their password, and returns an authentication token.
     *
     * @param request registration details
     * @return the authentication response containing a JWT token
     * @throws com.openclassrooms.mdd.exceptions.BadRequestException
     * if the email address or username already exists
     */
    public AuthResponse register(RegisterRequest request) {
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = userService.save(request, encodedPassword);

        String jwt = jwtService.generateToken(user);

        return new AuthResponse(jwt);
    }

    /**
     * Finds the user by username or email, verifies their password,
     * and initializes their authentication context.
     *
     * @param request login details
     * @return the authentication response containing a JWT token
     * @throws org.springframework.security.core.AuthenticationException
     * if the credentials are invalid
     */
    public AuthResponse login(LoginRequest request) {
        User user = userService.loadUserByUsernameOrEmail(request.getIdentifier());
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtService.generateToken(user);

        return new AuthResponse(jwt);
    }
}
