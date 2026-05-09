package com.taskflow.service;

import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.request.UpdateTaskRequest;
import com.taskflow.dto.response.PageResponse;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.entity.Task;
import com.taskflow.entity.Task.Priority;
import com.taskflow.entity.Task.Status;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Transactional
    public TaskResponse createTask(TaskRequest req, User currentUser) {
        Task task = Task.builder()
            .title(req.getTitle().trim())
            .description(req.getDescription())
            .status(req.getStatus()   != null ? req.getStatus()   : Status.TODO)
            .priority(req.getPriority() != null ? req.getPriority() : Priority.MEDIUM)
            .dueDate(req.getDueDate())
            .createdBy(currentUser)
            .build();

        if (req.getAssignedToId() != null) {
            User assignee = userRepository.findById(req.getAssignedToId())
                .orElseThrow(() -> new AppException("Assignee not found", HttpStatus.NOT_FOUND));
            task.setAssignedTo(assignee);
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getTasks(
        User currentUser,
        String statusStr,
        String priorityStr,
        int page, int size
    ) {
        Status   status   = statusStr   != null ? Status.valueOf(statusStr.toUpperCase().replace("-", "_"))   : null;
        Priority priority = priorityStr != null ? Priority.valueOf(priorityStr.toUpperCase()) : null;

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<Task> tasks;

        if (currentUser.getRole() == User.Role.ADMIN) {
            tasks = taskRepository.findAllFiltered(status, priority, pageable);
        } else {
            tasks = taskRepository.findByCreatedByFiltered(currentUser, status, priority, pageable);
        }

        return PageResponse.from(tasks, TaskResponse::from);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(String id, User currentUser) {
        Task task = findTaskOrThrow(id);
        checkAccess(task, currentUser);
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse updateTask(String id, UpdateTaskRequest req, User currentUser) {
        Task task = findTaskOrThrow(id);
        checkAccess(task, currentUser);

        if (req.getTitle()       != null) task.setTitle(req.getTitle().trim());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getStatus()      != null) task.setStatus(req.getStatus());
        if (req.getPriority()    != null) task.setPriority(req.getPriority());
        if (req.getDueDate()     != null) task.setDueDate(req.getDueDate());

        if (req.getAssignedToId() != null) {
            User assignee = userRepository.findById(req.getAssignedToId())
                .orElseThrow(() -> new AppException("Assignee not found", HttpStatus.NOT_FOUND));
            task.setAssignedTo(assignee);
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(String id, User currentUser) {
        Task task = findTaskOrThrow(id);
        checkAccess(task, currentUser);
        taskRepository.delete(task);
    }

    // ── Helpers ──────────────────────────────────────────────

    private Task findTaskOrThrow(String id) {
        return taskRepository.findById(id)
            .orElseThrow(() -> new AppException("Task not found", HttpStatus.NOT_FOUND));
    }

    private void checkAccess(Task task, User user) {
        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean isOwner = task.getCreatedBy().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new AppException("Not authorized to access this task", HttpStatus.FORBIDDEN);
        }
    }
}
