package com.taskflow.controller;

import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.request.UpdateTaskRequest;
import com.taskflow.dto.response.ApiResponse;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.entity.User;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock private TaskService taskService;

    @InjectMocks private TaskController controller;

    @Test
    void createTaskReturnsCreatedResponse() {
        User user = user();
        TaskRequest request = new TaskRequest();
        request.setTitle("Write tests");
        TaskResponse created = TaskResponse.builder().id("task-1").title("Write tests").build();
        when(taskService.createTask(request, user)).thenReturn(created);

        ResponseEntity<ApiResponse<TaskResponse>> response = controller.createTask(request, user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isTrue();
        assertThat(response.getBody().getData().getId()).isEqualTo("task-1");
    }

    @Test
    void getTaskWrapsServiceResponse() {
        User user = user();
        when(taskService.getTask("task-1", user)).thenReturn(TaskResponse.builder().id("task-1").build());

        ResponseEntity<ApiResponse<TaskResponse>> response = controller.getTask("task-1", user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().getId()).isEqualTo("task-1");
    }

    @Test
    void updateTaskWrapsServiceResponse() {
        User user = user();
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Updated");
        when(taskService.updateTask("task-1", request, user))
            .thenReturn(TaskResponse.builder().id("task-1").title("Updated").build());

        ResponseEntity<ApiResponse<TaskResponse>> response = controller.updateTask("task-1", request, user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().getTitle()).isEqualTo("Updated");
    }

    @Test
    void deleteTaskReturnsSuccessMessage() {
        User user = user();

        ResponseEntity<ApiResponse<Void>> response = controller.deleteTask("task-1", user);

        verify(taskService).deleteTask("task-1", user);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Task deleted successfully");
    }

    private static User user() {
        return User.builder()
            .id("user-1")
            .name("Ada")
            .email("ada@example.com")
            .password("encoded")
            .role(User.Role.USER)
            .build();
    }
}
