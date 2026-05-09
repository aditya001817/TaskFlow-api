package com.taskflow.controller;

import com.taskflow.dto.request.LoginRequest;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.dto.response.ApiResponse;
import com.taskflow.dto.response.AuthResponse;
import com.taskflow.dto.response.UserResponse;
import com.taskflow.entity.User;
import com.taskflow.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private AuthService authService;

    @InjectMocks private AuthController controller;

    @Test
    void registerReturnsCreatedAuthResponse() {
        RegisterRequest request = new RegisterRequest();
        AuthResponse auth = AuthResponse.builder()
            .success(true)
            .token("jwt-token")
            .user(UserResponse.builder().id("user-1").build())
            .build();
        when(authService.register(request)).thenReturn(auth);

        ResponseEntity<AuthResponse> response = controller.register(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isSameAs(auth);
    }

    @Test
    void loginReturnsOkAuthResponse() {
        LoginRequest request = new LoginRequest();
        AuthResponse auth = AuthResponse.builder().success(true).token("jwt-token").build();
        when(authService.login(request)).thenReturn(auth);

        ResponseEntity<AuthResponse> response = controller.login(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(auth);
    }

    @Test
    void meReturnsCurrentUser() {
        User user = User.builder()
            .id("user-1")
            .name("Ada")
            .email("ada@example.com")
            .password("encoded")
            .role(User.Role.USER)
            .build();

        ResponseEntity<ApiResponse<UserResponse>> response = controller.me(user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().getId()).isEqualTo("user-1");
        assertThat(response.getBody().getData().getEmail()).isEqualTo("ada@example.com");
    }
}
