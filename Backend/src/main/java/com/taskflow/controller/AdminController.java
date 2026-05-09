package com.taskflow.controller;

import com.taskflow.dto.response.*;
import com.taskflow.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")         // method-level RBAC (double protection)
@Tag(name = "Admin – Users", description = "Admin-only user management endpoints")
public class AdminController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "List all users (paginated)")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(
        @RequestParam(defaultValue = "1")  int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(userService.getAllUsers(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    @PutMapping("/{id}/role")
    @Operation(summary = "Update user role (user | admin)")
    public ResponseEntity<ApiResponse<UserResponse>> updateRole(
        @PathVariable String id,
        @RequestBody Map<String, String> body
    ) {
        String role = body.get("role");
        if (role == null || (!role.equalsIgnoreCase("user") && !role.equalsIgnoreCase("admin"))) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Role must be 'user' or 'admin'"));
        }
        return ResponseEntity.ok(ApiResponse.ok(userService.updateRole(id, role)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate a user account")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable String id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User deactivated", null));
    }
}
