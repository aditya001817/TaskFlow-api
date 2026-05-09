package com.taskflow.service;

import com.taskflow.dto.request.LoginRequest;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.dto.response.AuthResponse;
import com.taskflow.dto.response.UserResponse;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtTokenProvider      tokenProvider;
    private final AuthenticationManager authManager;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail().toLowerCase())) {
            throw new AppException("Email already registered", HttpStatus.CONFLICT);
        }

        User user = User.builder()
            .name(req.getName().trim())
            .email(req.getEmail().toLowerCase())
            .password(passwordEncoder.encode(req.getPassword()))
            .role(User.Role.USER)
            .build();

        userRepository.save(user);

        String token = tokenProvider.generateToken(user);
        return AuthResponse.builder()
            .success(true)
            .token(token)
            .user(UserResponse.from(user))
            .build();
    }

    public AuthResponse login(LoginRequest req) {
        // This throws BadCredentialsException / DisabledException — caught globally
        authManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getEmail().toLowerCase(), req.getPassword())
        );

        User user = userRepository.findByEmail(req.getEmail().toLowerCase())
            .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        String token = tokenProvider.generateToken(user);
        return AuthResponse.builder()
            .success(true)
            .token(token)
            .user(UserResponse.from(user))
            .build();
    }
}
