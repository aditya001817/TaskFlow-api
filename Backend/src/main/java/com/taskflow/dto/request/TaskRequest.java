package com.taskflow.dto.request;

import com.taskflow.entity.Task.Priority;
import com.taskflow.entity.Task.Status;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be 3–100 characters")
    private String title;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    private Status status;

    private Priority priority;

    private LocalDate dueDate;

    private String assignedToId;
}
