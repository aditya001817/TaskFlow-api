package com.taskflow.dto.response;

import com.taskflow.entity.User;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String        id;
    private String        name;
    private String        email;
    private String        role;
    private boolean       active;
    private LocalDateTime createdAt;

    public static UserResponse from(User u) {
        return UserResponse.builder()
            .id(u.getId())
            .name(u.getName())
            .email(u.getEmail())
            .role(u.getRole().name().toLowerCase())
            .active(u.isActive())
            .createdAt(u.getCreatedAt())
            .build();
    }
}
