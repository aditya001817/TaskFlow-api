package com.taskflow.service;

import com.taskflow.dto.request.LoginRequest;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.dto.response.AuthResponse;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider tokenProvider;
    @Mock private AuthenticationManager authManager;

    @InjectMocks private AuthService authService;

    @Test
    void registerCreatesLowercaseTrimmedUserWithDefaultsAndToken() {
        RegisterRequest request = registerRequest("  Ada Lovelace  ", "ADA@Example.COM", "secret1");
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId("user-1");
            return user;
        });
        when(tokenProvider.generateToken(any(User.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        assertThat(savedUser.getValue().getName()).isEqualTo("Ada Lovelace");
        assertThat(savedUser.getValue().getEmail()).isEqualTo("ada@example.com");
        assertThat(savedUser.getValue().getPassword()).isEqualTo("encoded-password");
        assertThat(savedUser.getValue().getRole()).isEqualTo(User.Role.USER);
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUser().getEmail()).isEqualTo("ada@example.com");
        assertThat(response.getUser().getRole()).isEqualTo("user");
    }

    @Test
    void registerRejectsDuplicateEmailBeforeEncodingPassword() {
        RegisterRequest request = registerRequest("Ada", "ADA@Example.COM", "secret1");
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(AppException.class)
            .satisfies(ex -> assertThat(((AppException) ex).getStatus()).isEqualTo(HttpStatus.CONFLICT))
            .hasMessage("Email already registered");

        verifyNoInteractions(passwordEncoder, tokenProvider);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginAuthenticatesLowercaseEmailAndReturnsToken() {
        LoginRequest request = loginRequest("ADA@Example.COM", "secret1");
        User user = user("user-1", "Ada", "ada@example.com", User.Role.USER);
        when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        verify(authManager).authenticate(
            new UsernamePasswordAuthenticationToken("ada@example.com", "secret1")
        );
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUser().getId()).isEqualTo("user-1");
    }

    @Test
    void loginThrowsNotFoundWhenAuthenticatedUserRecordIsMissing() {
        LoginRequest request = loginRequest("missing@example.com", "secret1");
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
            .isInstanceOf(AppException.class)
            .satisfies(ex -> assertThat(((AppException) ex).getStatus()).isEqualTo(HttpStatus.NOT_FOUND))
            .hasMessage("User not found");

        verify(tokenProvider, never()).generateToken(any());
    }

    private static RegisterRequest registerRequest(String name, String email, String password) {
        RegisterRequest request = new RegisterRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    private static LoginRequest loginRequest(String email, String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    private static User user(String id, String name, String email, User.Role role) {
        return User.builder()
            .id(id)
            .name(name)
            .email(email)
            .password("encoded")
            .role(role)
            .build();
    }
}
