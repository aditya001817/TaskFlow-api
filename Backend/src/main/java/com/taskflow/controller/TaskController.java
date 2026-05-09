package com.taskflow.controller;

import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.request.UpdateTaskRequest;
import com.taskflow.dto.response.*;
import com.taskflow.entity.User;
import com.taskflow.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Create, read, update, and delete tasks")
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    @Operation(summary = "Get tasks (admin: all, user: own) with optional filtering")
    public ResponseEntity<PageResponse<TaskResponse>> getTasks(
        @AuthenticationPrincipal User user,
        @Parameter(description = "Filter by status: todo | in-progress | done")
        @RequestParam(required = false) String status,
        @Parameter(description = "Filter by priority: low | medium | high")
        @RequestParam(required = false) String priority,
        @RequestParam(defaultValue = "1")  int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(taskService.getTasks(user, status, priority, page, size));
    }

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
        @Valid @RequestBody TaskRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.ok(taskService.createTask(req, user)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single task by ID")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(
        @PathVariable String id,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.getTask(id, user)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
        @PathVariable String id,
        @Valid @RequestBody UpdateTaskRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(ApiResponse.ok(taskService.updateTask(id, req, user)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
        @PathVariable String id,
        @AuthenticationPrincipal User user
    ) {
        taskService.deleteTask(id, user);
        return ResponseEntity.ok(ApiResponse.ok("Task deleted successfully", null));
    }
}
