package com.taskflow.security;

import com.taskflow.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    @Test
    void generatedTokenContainsUsernameAndValidatesForSameUser() {
        JwtTokenProvider provider = provider(60_000);
        User user = user("ada@example.com");

        String token = provider.generateToken(user);

        assertThat(provider.extractUsername(token)).isEqualTo("ada@example.com");
        assertThat(provider.isTokenValid(token, user)).isTrue();
    }

    @Test
    void tokenDoesNotValidateForDifferentUser() {
        JwtTokenProvider provider = provider(60_000);

        String token = provider.generateToken(user("ada@example.com"));

        assertThat(provider.isTokenValid(token, user("grace@example.com"))).isFalse();
    }

    @Test
    void expiredTokenIsInvalid() {
        JwtTokenProvider provider = provider(-1);

        String token = provider.generateToken(user("ada@example.com"));

        assertThat(provider.isTokenValid(token, user("ada@example.com"))).isFalse();
    }

    @Test
    void malformedTokenIsInvalid() {
        JwtTokenProvider provider = provider(60_000);

        assertThat(provider.isTokenValid("not-a-jwt", user("ada@example.com"))).isFalse();
    }

    private static JwtTokenProvider provider(long expirationMs) {
        JwtTokenProvider provider = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider, "jwtSecret", "test-secret-key-at-least-32-chars-long");
        ReflectionTestUtils.setField(provider, "jwtExpirationMs", expirationMs);
        return provider;
    }

    private static User user(String email) {
        return User.builder()
            .id(email)
            .name("Ada")
            .email(email)
            .password("encoded")
            .role(User.Role.USER)
            .build();
    }
}
