package com.openclassrooms.mdd.security.service;

import com.openclassrooms.mdd.dto.AuthResponse;
import com.openclassrooms.mdd.dto.LoginRequest;
import com.openclassrooms.mdd.dto.RegisterRequest;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.security.config.JwtService;
import com.openclassrooms.mdd.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = userService.save(request, encodedPassword);

        String jwt = jwtService.generateToken(user);

        return new AuthResponse(jwt);
    }

    public AuthResponse login(LoginRequest request) {
        return null;
    }
}
