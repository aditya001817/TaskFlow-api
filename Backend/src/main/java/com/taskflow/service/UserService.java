package com.taskflow.service;

import com.taskflow.dto.response.PageResponse;
import com.taskflow.dto.response.UserResponse;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
import com.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<User> users  = userRepository.findAll(pageable);
        return PageResponse.from(users, UserResponse::from);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(String id) {
        return UserResponse.from(findOrThrow(id));
    }

    @Transactional
    public UserResponse updateRole(String id, String role) {
        User user = findOrThrow(id);
        user.setRole(User.Role.valueOf(role.toUpperCase()));
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void deactivateUser(String id) {
        User user = findOrThrow(id);
        user.setActive(false);
        userRepository.save(user);
    }

    private User findOrThrow(String id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
    }
}
