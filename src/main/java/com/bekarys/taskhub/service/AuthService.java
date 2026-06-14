package com.bekarys.taskhub.service;

import com.bekarys.taskhub.dto.auth.AuthResponse;
import com.bekarys.taskhub.dto.auth.LoginRequest;
import com.bekarys.taskhub.dto.auth.RegisterRequest;
import com.bekarys.taskhub.exception.ConflictException;
import com.bekarys.taskhub.exception.ValidationException;
import com.bekarys.taskhub.mapper.UserMapper;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.model.UserRole;
import com.bekarys.taskhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedName = request.getName().trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Email already exists");
        }

        User user = new User();
        user.setName(normalizedName);
        user.setEmail(normalizedEmail);
        user.setPhone(normalizeNullable(request.getPhone()));
        user.setAge(request.getAge());
        user.setRole(UserRole.USER);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        String accessToken = jwtService.generateToken(savedUser);

        return AuthResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .user(userMapper.toResponse(savedUser))
                .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ValidationException("Invalid email or password"));

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new ValidationException("Invalid email or password");
        }

        String accessToken = jwtService.generateToken(user);

        return AuthResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .user(userMapper.toResponse(user))
                .build();
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        if (trimmed.isEmpty()) {
            return null;
        }

        return trimmed;
    }
}