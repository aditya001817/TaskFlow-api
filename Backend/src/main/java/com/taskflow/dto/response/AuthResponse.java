package com.taskflow.dto.response;

import lombok.*;

@Data
@AllArgsConstructor
@Builder
public class AuthResponse {
    private boolean success;
    private String  token;
    private UserResponse user;
}
