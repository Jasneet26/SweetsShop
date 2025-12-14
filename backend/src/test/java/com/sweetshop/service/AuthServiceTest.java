package com.sweetshop.service;

import com.sweetshop.dto.AuthResponse;
import com.sweetshop.dto.LoginRequest;
import com.sweetshop.dto.RegisterRequest;
import com.sweetshop.entity.Role;
import com.sweetshop.entity.User;
import com.sweetshop.exception.DuplicateResourceException;
import com.sweetshop.exception.InvalidCredentialsException;
import com.sweetshop.repository.UserRepository;
import com.sweetshop.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

/**
 * Unit Tests for AuthService
 * 
 * Testing authentication and registration logic
 */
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

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .fullName("Test User")
                .role(Role.USER)
                .isActive(true)
                .build();

        registerRequest = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .fullName("Test User")
                .build();

        loginRequest = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();
    }

    @Nested
    @DisplayName("Registration Tests")
    class RegistrationTests {

        @Test
        @DisplayName("Should register user successfully when credentials are unique")
        void register_WhenCredentialsUnique_ShouldReturnAuthResponse() {
            // Given
            given(userRepository.existsByUsername(registerRequest.getUsername())).willReturn(false);
            given(userRepository.existsByEmail(registerRequest.getEmail())).willReturn(false);
            given(passwordEncoder.encode(registerRequest.getPassword())).willReturn("encodedPassword");
            given(userRepository.save(any(User.class))).willReturn(testUser);
            given(jwtService.generateToken(any(User.class))).willReturn("jwt.token.here");

            // When
            AuthResponse result = authService.register(registerRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getToken()).isEqualTo("jwt.token.here");
            assertThat(result.getUsername()).isEqualTo(testUser.getUsername());
            assertThat(result.getEmail()).isEqualTo(testUser.getEmail());
            assertThat(result.getRole()).isEqualTo(Role.USER);

            then(userRepository).should().save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when username already exists")
        void register_WhenUsernameExists_ShouldThrowException() {
            // Given
            given(userRepository.existsByUsername(registerRequest.getUsername())).willReturn(true);

            // When/Then
            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("username");

            then(userRepository).should(never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when email already exists")
        void register_WhenEmailExists_ShouldThrowException() {
            // Given
            given(userRepository.existsByUsername(registerRequest.getUsername())).willReturn(false);
            given(userRepository.existsByEmail(registerRequest.getEmail())).willReturn(true);

            // When/Then
            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("email");

            then(userRepository).should(never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully with valid credentials")
        void login_WhenCredentialsValid_ShouldReturnAuthResponse() {
            // Given
            given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .willReturn(new UsernamePasswordAuthenticationToken(testUser, null));
            given(userRepository.findByUsername(loginRequest.getUsername()))
                    .willReturn(Optional.of(testUser));
            given(jwtService.generateToken(testUser)).willReturn("jwt.token.here");

            // When
            AuthResponse result = authService.login(loginRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getToken()).isEqualTo("jwt.token.here");
            assertThat(result.getUsername()).isEqualTo(testUser.getUsername());
        }

        @Test
        @DisplayName("Should throw exception with invalid credentials")
        void login_WhenCredentialsInvalid_ShouldThrowException() {
            // Given
            given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .willThrow(new BadCredentialsException("Bad credentials"));

            // When/Then
            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(InvalidCredentialsException.class);
        }

        @Test
        @DisplayName("Should throw exception when user not found after authentication")
        void login_WhenUserNotFound_ShouldThrowException() {
            // Given
            given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .willReturn(new UsernamePasswordAuthenticationToken(testUser, null));
            given(userRepository.findByUsername(loginRequest.getUsername()))
                    .willReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(InvalidCredentialsException.class);
        }
    }

    @Nested
    @DisplayName("Admin Registration Tests")
    class AdminRegistrationTests {

        @Test
        @DisplayName("Should register admin with ADMIN role")
        void registerAdmin_ShouldCreateAdminUser() {
            // Given
            User adminUser = User.builder()
                    .id(1L)
                    .username("admin")
                    .email("admin@example.com")
                    .password("encodedPassword")
                    .fullName("Admin User")
                    .role(Role.ADMIN)
                    .isActive(true)
                    .build();

            given(userRepository.existsByUsername(any())).willReturn(false);
            given(userRepository.existsByEmail(any())).willReturn(false);
            given(passwordEncoder.encode(any())).willReturn("encodedPassword");
            given(userRepository.save(any(User.class))).willReturn(adminUser);
            given(jwtService.generateToken(any(User.class))).willReturn("admin.jwt.token");

            // When
            AuthResponse result = authService.registerAdmin(registerRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getRole()).isEqualTo(Role.ADMIN);
        }
    }
}
