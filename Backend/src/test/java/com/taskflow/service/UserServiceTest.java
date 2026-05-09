package com.taskflow.service;

import com.taskflow.dto.response.PageResponse;
import com.taskflow.dto.response.UserResponse;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;

    @InjectMocks private UserService userService;

    @Test
    void getAllUsersReturnsMappedPageAndRequestedPageable() {
        User ada = user("user-1", User.Role.USER);
        when(userRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(ada)));

        PageResponse<UserResponse> response = userService.getAllUsers(3, 20);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).findAll(pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(2);
        assertThat(pageable.getValue().getPageSize()).isEqualTo(20);
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getCount()).isEqualTo(1);
        assertThat(response.getData()).extracting(UserResponse::getId).containsExactly("user-1");
    }

    @Test
    void getUserByIdReturnsMappedUser() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user("user-1", User.Role.ADMIN)));

        UserResponse response = userService.getUserById("user-1");

        assertThat(response.getId()).isEqualTo("user-1");
        assertThat(response.getRole()).isEqualTo("admin");
    }

    @Test
    void getUserByIdRejectsMissingUser() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById("missing"))
            .isInstanceOf(AppException.class)
            .satisfies(ex -> assertThat(((AppException) ex).getStatus()).isEqualTo(HttpStatus.NOT_FOUND))
            .hasMessage("User not found");
    }

    @Test
    void updateRoleAcceptsCaseInsensitiveRole() {
        User user = user("user-1", User.Role.USER);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateRole("user-1", "AdMiN");

        assertThat(user.getRole()).isEqualTo(User.Role.ADMIN);
        assertThat(response.getRole()).isEqualTo("admin");
    }

    @Test
    void updateRoleRejectsInvalidRole() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user("user-1", User.Role.USER)));

        assertThatThrownBy(() -> userService.updateRole("user-1", "manager"))
            .isInstanceOf(IllegalArgumentException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void deactivateUserMarksAccountInactive() {
        User user = user("user-1", User.Role.USER);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.deactivateUser("user-1");

        assertThat(user.isActive()).isFalse();
        verify(userRepository).save(user);
    }

    private static User user(String id, User.Role role) {
        return User.builder()
            .id(id)
            .name("Ada")
            .email(id + "@example.com")
            .password("encoded")
            .role(role)
            .build();
    }
}
