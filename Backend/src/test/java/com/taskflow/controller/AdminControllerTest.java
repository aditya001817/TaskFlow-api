package com.taskflow.controller;

import com.taskflow.dto.response.ApiResponse;
import com.taskflow.dto.response.UserResponse;
import com.taskflow.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock private UserService userService;

    @InjectMocks private AdminController controller;

    @Test
    void updateRoleRejectsMissingRole() {
        ResponseEntity<ApiResponse<UserResponse>> response = controller.updateRole("user-1", Map.of());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        verifyNoInteractions(userService);
    }

    @Test
    void updateRoleRejectsInvalidRole() {
        ResponseEntity<ApiResponse<UserResponse>> response = controller.updateRole("user-1", Map.of("role", "manager"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Role must be 'user' or 'admin'");
        verifyNoInteractions(userService);
    }

    @Test
    void updateRoleDelegatesValidRole() {
        UserResponse updated = UserResponse.builder().id("user-1").role("admin").build();
        when(userService.updateRole("user-1", "admin")).thenReturn(updated);

        ResponseEntity<ApiResponse<UserResponse>> response = controller.updateRole("user-1", Map.of("role", "admin"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().getRole()).isEqualTo("admin");
    }

    @Test
    void deactivateUserReturnsSuccessMessage() {
        ResponseEntity<ApiResponse<Void>> response = controller.deactivateUser("user-1");

        verify(userService).deactivateUser("user-1");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("User deactivated");
    }
}
