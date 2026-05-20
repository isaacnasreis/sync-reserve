package com.syncreserve.domain.service;

import com.syncreserve.application.dto.AuthResponse;
import com.syncreserve.application.dto.LoginRequest;
import com.syncreserve.application.dto.RegisterRequest;
import com.syncreserve.application.mapper.UserMapper;
import com.syncreserve.domain.model.Role;
import com.syncreserve.domain.model.User;
import com.syncreserve.domain.repository.UserRepository;
import com.syncreserve.infrastructure.exception.BusinessException;
import com.syncreserve.infrastructure.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserMapper userMapper;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder,
                jwtService, authenticationManager, userMapper);
    }

    @Nested
    @DisplayName("Registration")
    class Registration {

        @Test
        @DisplayName("Should register a new user successfully")
        void shouldRegisterUser() {
            RegisterRequest request = new RegisterRequest("John", "john@test.com", "password123");
            User savedUser = User.builder()
                    .id(1L).name("John").email("john@test.com")
                    .password("encoded").role(Role.EMPLOYEE).active(true)
                    .build();

            when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenReturn(savedUser);
            when(jwtService.generateAccessToken(savedUser)).thenReturn("access-token");
            when(jwtService.generateRefreshToken(savedUser)).thenReturn("refresh-token");

            AuthResponse response = authService.register(request);

            assertThat(response.accessToken()).isEqualTo("access-token");
            assertThat(response.email()).isEqualTo("john@test.com");
            assertThat(response.role()).isEqualTo("EMPLOYEE");
        }

        @Test
        @DisplayName("Should throw when email already exists")
        void shouldThrowWhenEmailExists() {
            RegisterRequest request = new RegisterRequest("John", "existing@test.com", "password123");

            when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Email already registered");
        }
    }

    @Nested
    @DisplayName("Login")
    class Login {

        @Test
        @DisplayName("Should login successfully with valid credentials")
        void shouldLoginSuccessfully() {
            LoginRequest request = new LoginRequest("john@test.com", "password123");
            User user = User.builder()
                    .id(1L).name("John").email("john@test.com")
                    .password("encoded").role(Role.EMPLOYEE).active(true)
                    .build();

            when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(user));
            when(jwtService.generateAccessToken(user)).thenReturn("access-token");
            when(jwtService.generateRefreshToken(user)).thenReturn("refresh-token");

            AuthResponse response = authService.login(request);

            assertThat(response.accessToken()).isEqualTo("access-token");
            assertThat(response.email()).isEqualTo("john@test.com");
        }
    }
}