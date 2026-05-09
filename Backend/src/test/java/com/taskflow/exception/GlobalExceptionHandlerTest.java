package com.taskflow.exception;

import com.taskflow.dto.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void appExceptionUsesEmbeddedStatusAndMessage() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleAppException(
            new AppException("Task not found", HttpStatus.NOT_FOUND)
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isFalse();
        assertThat(response.getBody().getMessage()).isEqualTo("Task not found");
    }

    @Test
    void badCredentialsReturnUnauthorized() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleBadCredentials(
            new BadCredentialsException("bad")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Invalid email or password");
    }

    @Test
    void disabledAccountReturnsForbidden() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleDisabled(
            new DisabledException("disabled")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Account is deactivated");
    }

    @Test
    void accessDeniedReturnsForbidden() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleAccessDenied(
            new AccessDeniedException("denied")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Access denied: insufficient permissions");
    }

    @Test
    void dataIntegrityWithEmailMessageReturnsDuplicateEmailConflict() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleDataIntegrity(
            new DataIntegrityViolationException("duplicate key users_email_key")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Email already registered");
    }

    @Test
    void dataIntegrityWithoutEmailMessageReturnsGenericConflict() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleDataIntegrity(
            new DataIntegrityViolationException("duplicate key")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).startsWith("Duplicate entry");
    }

    @Test
    void unexpectedExceptionReturnsInternalServerError() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleAll(new RuntimeException("boom"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Internal server error");
    }
}
