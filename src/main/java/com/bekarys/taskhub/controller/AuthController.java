package com.bekarys.taskhub.controller;

import com.bekarys.taskhub.dto.auth.AuthResponse;
import com.bekarys.taskhub.dto.auth.LoginRequest;
import com.bekarys.taskhub.dto.auth.RegisterRequest;
import com.bekarys.taskhub.dto.user.UserResponse;
import com.bekarys.taskhub.mapper.UserMapper;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal User currentUser) {
        return userMapper.toResponse(currentUser);
    }
}
