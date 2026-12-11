package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.dto.responses.UserResponse;
import com.openclassrooms.mdd.dto.requests.UserRequest;
import com.openclassrooms.mdd.mappers.UserMapper;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("")
    public ResponseEntity<UserResponse> me() {
        User me = userService.me();

        UserResponse response = userMapper.toDto(me);
        return ResponseEntity.ok(response);
    }

    @PutMapping("")
    public ResponseEntity<UserResponse> updateMe(@Valid @RequestBody UserRequest request) {
        User updatedUser = userService.updateMe(request);
        return ResponseEntity.ok(userMapper.toDto(updatedUser));
    }

}
