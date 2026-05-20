package com.syncreserve.infrastructure.security;

import com.syncreserve.domain.model.Role;
import com.syncreserve.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "dGVzdFNlY3JldEtleUZvckpXVDIwMjUhIQ==dGVzdFNlY3JldEtleUZvckpXVDIwMjUhIQ==",
                3600000,
                86400000);
    }

    @Test
    @DisplayName("Should generate and validate access token")
    void shouldGenerateAndValidateToken() {
        User user = User.builder()
                .id(1L).email("user@test.com").name("Test")
                .role(Role.EMPLOYEE).build();

        String token = jwtService.generateAccessToken(user);

        assertThat(token).isNotNull();
        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.extractEmail(token)).isEqualTo("user@test.com");
        assertThat(jwtService.extractUserId(token)).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should generate and validate refresh token")
    void shouldGenerateRefreshToken() {
        User user = User.builder()
                .id(1L).email("admin@test.com").name("Admin")
                .role(Role.ADMIN).build();

        String token = jwtService.generateRefreshToken(user);

        assertThat(token).isNotNull();
        assertThat(jwtService.isValid(token)).isTrue();
    }

    @Test
    @DisplayName("Should reject invalid token")
    void shouldRejectInvalidToken() {
        assertThat(jwtService.isValid("invalid-token")).isFalse();
    }
}