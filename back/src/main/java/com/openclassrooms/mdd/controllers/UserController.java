package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.dto.requests.UserRequest;
import com.openclassrooms.mdd.dto.responses.AuthResponse;
import com.openclassrooms.mdd.dto.responses.UserResponse;
import com.openclassrooms.mdd.mappers.UserMapper;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.security.config.JwtService;
import com.openclassrooms.mdd.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    @GetMapping("")
    public ResponseEntity<UserResponse> me() {
        User me = userService.me();

        UserResponse response = userMapper.toDto(me);
        return ResponseEntity.ok(response);
    }

    @PutMapping("")
    public ResponseEntity<AuthResponse> updateMe(@Valid @RequestBody UserRequest request) {
        User updatedUser = userService.updateMe(request);
        String jwt = jwtService.generateToken(updatedUser);
        return ResponseEntity.ok(new AuthResponse(jwt));
    }

}
