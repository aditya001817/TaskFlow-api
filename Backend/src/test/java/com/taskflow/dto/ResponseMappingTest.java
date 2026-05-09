package com.taskflow.dto;

import com.taskflow.dto.response.ApiResponse;
import com.taskflow.dto.response.PageResponse;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.dto.response.UserResponse;
import com.taskflow.entity.Task;
import com.taskflow.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResponseMappingTest {

    @Test
    void apiResponseOkWithDataMarksSuccess() {
        ApiResponse<String> response = ApiResponse.ok("payload");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isEqualTo("payload");
        assertThat(response.getMessage()).isNull();
    }

    @Test
    void apiResponseOkWithMessageAndDataMarksSuccess() {
        ApiResponse<String> response = ApiResponse.ok("Saved", "payload");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Saved");
        assertThat(response.getData()).isEqualTo("payload");
    }

    @Test
    void apiResponseErrorMarksFailure() {
        ApiResponse<Void> response = ApiResponse.error("Invalid request");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("Invalid request");
        assertThat(response.getData()).isNull();
    }

    @Test
    void userResponseHidesPasswordAndFormatsRole() {
        User user = user("user-1", User.Role.ADMIN);

        UserResponse response = UserResponse.from(user);

        assertThat(response.getId()).isEqualTo("user-1");
        assertThat(response.getEmail()).isEqualTo("user-1@example.com");
        assertThat(response.getRole()).isEqualTo("admin");
        assertThat(response.isActive()).isTrue();
    }

    @Test
    void taskResponseFormatsEnumsAndNestedUsers() {
        User owner = user("owner", User.Role.USER);
        User assignee = user("assignee", User.Role.ADMIN);
        Task task = Task.builder()
            .id("task-1")
            .title("Write tests")
            .description("Add coverage")
            .status(Task.Status.IN_PROGRESS)
            .priority(Task.Priority.HIGH)
            .dueDate(LocalDate.of(2026, 5, 10))
            .createdBy(owner)
            .assignedTo(assignee)
            .build();

        TaskResponse response = TaskResponse.from(task);

        assertThat(response.getId()).isEqualTo("task-1");
        assertThat(response.getStatus()).isEqualTo("in-progress");
        assertThat(response.getPriority()).isEqualTo("high");
        assertThat(response.getCreatedBy().getId()).isEqualTo("owner");
        assertThat(response.getAssignedTo().getRole()).isEqualTo("admin");
    }

    @Test
    void pageResponseMapsContentAndMetadata() {
        var page = new PageImpl<>(
            List.of("a", "bb"),
            PageRequest.of(2, 2),
            7
        );

        PageResponse<Integer> response = PageResponse.from(page, String::length);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).containsExactly(1, 2);
        assertThat(response.getCount()).isEqualTo(2);
        assertThat(response.getTotal()).isEqualTo(7);
        assertThat(response.getPage()).isEqualTo(3);
        assertThat(response.getTotalPages()).isEqualTo(4);
    }

    private static User user(String id, User.Role role) {
        return User.builder()
            .id(id)
            .name(id)
            .email(id + "@example.com")
            .password("encoded")
            .role(role)
            .active(true)
            .build();
    }
}
