package com.taskflow.service;

import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.request.UpdateTaskRequest;
import com.taskflow.dto.response.PageResponse;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.entity.Task;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private TaskService taskService;

    @Test
    void createTaskDefaultsStatusAndPriorityWhenMissing() {
        User owner = user("owner", User.Role.USER);
        TaskRequest request = new TaskRequest();
        request.setTitle("  Write tests  ");
        request.setDescription("Cover service behavior");
        request.setDueDate(LocalDate.of(2026, 5, 10));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId("task-1");
            return task;
        });

        TaskResponse response = taskService.createTask(request, owner);

        ArgumentCaptor<Task> savedTask = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(savedTask.capture());
        assertThat(savedTask.getValue().getTitle()).isEqualTo("Write tests");
        assertThat(savedTask.getValue().getStatus()).isEqualTo(Task.Status.TODO);
        assertThat(savedTask.getValue().getPriority()).isEqualTo(Task.Priority.MEDIUM);
        assertThat(savedTask.getValue().getCreatedBy()).isSameAs(owner);
        assertThat(response.getStatus()).isEqualTo("todo");
        assertThat(response.getPriority()).isEqualTo("medium");
    }

    @Test
    void createTaskUsesExplicitStatusPriorityAndAssignee() {
        User owner = user("owner", User.Role.USER);
        User assignee = user("assignee", User.Role.USER);
        TaskRequest request = new TaskRequest();
        request.setTitle("Implement API");
        request.setStatus(Task.Status.IN_PROGRESS);
        request.setPriority(Task.Priority.HIGH);
        request.setAssignedToId("assignee");
        when(userRepository.findById("assignee")).thenReturn(Optional.of(assignee));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.createTask(request, owner);

        assertThat(response.getStatus()).isEqualTo("in-progress");
        assertThat(response.getPriority()).isEqualTo("high");
        assertThat(response.getAssignedTo().getId()).isEqualTo("assignee");
    }

    @Test
    void createTaskRejectsMissingAssignee() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Implement API");
        request.setAssignedToId("missing");
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(request, user("owner", User.Role.USER)))
            .isInstanceOf(AppException.class)
            .satisfies(ex -> assertThat(((AppException) ex).getStatus()).isEqualTo(HttpStatus.NOT_FOUND))
            .hasMessage("Assignee not found");

        verify(taskRepository, never()).save(any());
    }

    @Test
    void getTasksForAdminQueriesAllTasksWithConvertedFilters() {
        User admin = user("admin", User.Role.ADMIN);
        Task task = task("task-1", user("owner", User.Role.USER));
        when(taskRepository.findAllFiltered(eq(Task.Status.IN_PROGRESS), eq(Task.Priority.HIGH), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(task)));

        PageResponse<TaskResponse> response = taskService.getTasks(admin, "in-progress", "high", 2, 5);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(taskRepository).findAllFiltered(eq(Task.Status.IN_PROGRESS), eq(Task.Priority.HIGH), pageable.capture());
        verify(taskRepository, never()).findByCreatedByFiltered(any(), any(), any(), any());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageable.getValue().getPageSize()).isEqualTo(5);
        assertThat(response.getCount()).isEqualTo(1);
        assertThat(response.getPage()).isEqualTo(1);
    }

    @Test
    void getTasksForUserQueriesOnlyOwnTasks() {
        User owner = user("owner", User.Role.USER);
        Task task = task("task-1", owner);
        when(taskRepository.findByCreatedByFiltered(eq(owner), isNull(), eq(Task.Priority.LOW), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(task)));

        PageResponse<TaskResponse> response = taskService.getTasks(owner, null, "LOW", 1, 10);

        verify(taskRepository).findByCreatedByFiltered(eq(owner), isNull(), eq(Task.Priority.LOW), any(Pageable.class));
        verify(taskRepository, never()).findAllFiltered(any(), any(), any());
        assertThat(response.getData()).extracting(TaskResponse::getId).containsExactly("task-1");
    }

    @Test
    void getTasksRejectsInvalidStatus() {
        assertThatThrownBy(() -> taskService.getTasks(user("owner", User.Role.USER), "blocked", null, 1, 10))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getTaskAllowsOwner() {
        User owner = user("owner", User.Role.USER);
        Task task = task("task-1", owner);
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

        TaskResponse response = taskService.getTask("task-1", owner);

        assertThat(response.getId()).isEqualTo("task-1");
    }

    @Test
    void getTaskAllowsAdminForAnyTask() {
        Task task = task("task-1", user("owner", User.Role.USER));
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

        TaskResponse response = taskService.getTask("task-1", user("admin", User.Role.ADMIN));

        assertThat(response.getId()).isEqualTo("task-1");
    }

    @Test
    void getTaskRejectsNonOwner() {
        Task task = task("task-1", user("owner", User.Role.USER));
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.getTask("task-1", user("other", User.Role.USER)))
            .isInstanceOf(AppException.class)
            .satisfies(ex -> assertThat(((AppException) ex).getStatus()).isEqualTo(HttpStatus.FORBIDDEN))
            .hasMessage("Not authorized to access this task");
    }

    @Test
    void getTaskRejectsMissingTask() {
        when(taskRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask("missing", user("owner", User.Role.USER)))
            .isInstanceOf(AppException.class)
            .satisfies(ex -> assertThat(((AppException) ex).getStatus()).isEqualTo(HttpStatus.NOT_FOUND))
            .hasMessage("Task not found");
    }

    @Test
    void updateTaskAppliesOnlyProvidedFields() {
        User owner = user("owner", User.Role.USER);
        Task task = task("task-1", owner);
        task.setDescription("Old description");
        task.setPriority(Task.Priority.LOW);
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("  Updated title  ");
        request.setStatus(Task.Status.DONE);
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        TaskResponse response = taskService.updateTask("task-1", request, owner);

        assertThat(response.getTitle()).isEqualTo("Updated title");
        assertThat(response.getDescription()).isEqualTo("Old description");
        assertThat(response.getStatus()).isEqualTo("done");
        assertThat(response.getPriority()).isEqualTo("low");
    }

    @Test
    void updateTaskCanChangeAssignee() {
        User owner = user("owner", User.Role.USER);
        User assignee = user("assignee", User.Role.USER);
        Task task = task("task-1", owner);
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setAssignedToId("assignee");
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));
        when(userRepository.findById("assignee")).thenReturn(Optional.of(assignee));
        when(taskRepository.save(task)).thenReturn(task);

        TaskResponse response = taskService.updateTask("task-1", request, owner);

        assertThat(response.getAssignedTo().getId()).isEqualTo("assignee");
    }

    @Test
    void deleteTaskDeletesWhenOwnerHasAccess() {
        User owner = user("owner", User.Role.USER);
        Task task = task("task-1", owner);
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

        taskService.deleteTask("task-1", owner);

        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTaskRejectsUnauthorizedUser() {
        Task task = task("task-1", user("owner", User.Role.USER));
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.deleteTask("task-1", user("other", User.Role.USER)))
            .isInstanceOf(AppException.class)
            .satisfies(ex -> assertThat(((AppException) ex).getStatus()).isEqualTo(HttpStatus.FORBIDDEN));

        verify(taskRepository, never()).delete(any());
    }

    private static User user(String id, User.Role role) {
        return User.builder()
            .id(id)
            .name(id)
            .email(id + "@example.com")
            .password("encoded")
            .role(role)
            .build();
    }

    private static Task task(String id, User owner) {
        return Task.builder()
            .id(id)
            .title("Task " + id)
            .description("Description")
            .status(Task.Status.TODO)
            .priority(Task.Priority.MEDIUM)
            .createdBy(owner)
            .build();
    }
}
