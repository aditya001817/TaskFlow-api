package com.taskflow.dto.response;

import com.taskflow.entity.Task;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private String        id;
    private String        title;
    private String        description;
    private String        status;
    private String        priority;
    private LocalDate     dueDate;
    private UserResponse  createdBy;
    private UserResponse  assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TaskResponse from(Task t) {
        return TaskResponse.builder()
            .id(t.getId())
            .title(t.getTitle())
            .description(t.getDescription())
            .status(t.getStatus().name().toLowerCase().replace("_", "-"))
            .priority(t.getPriority().name().toLowerCase())
            .dueDate(t.getDueDate())
            .createdBy(t.getCreatedBy() != null ? UserResponse.from(t.getCreatedBy()) : null)
            .assignedTo(t.getAssignedTo() != null ? UserResponse.from(t.getAssignedTo()) : null)
            .createdAt(t.getCreatedAt())
            .updatedAt(t.getUpdatedAt())
            .build();
    }
}
