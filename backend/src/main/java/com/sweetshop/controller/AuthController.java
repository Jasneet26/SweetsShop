package com.sweetshop.controller;

import com.sweetshop.dto.*;
import com.sweetshop.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller - Handles user registration and login.
 * Public endpoints (no authentication required).
 * 
 * API Endpoints:
 * POST /api/auth/register - Register a new user
 * POST /api/auth/login - Login and get JWT token
 * POST /api/auth/register-admin - Register an admin (for setup)
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user
     * 
     * POST /api/auth/register
     * 
     * Request Body:
     * {
     *   "username": "john_doe",
     *   "email": "john@example.com",
     *   "password": "password123",
     *   "fullName": "John Doe"
     * }
     * 
     * Response:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "tokenType": "Bearer",
     *   "userId": 1,
     *   "username": "john_doe",
     *   "email": "john@example.com",
     *   "fullName": "John Doe",
     *   "role": "USER",
     *   "message": "Authentication successful"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "User registered successfully"));
    }

    /**
     * Login user
     * 
     * POST /api/auth/login
     * 
     * Request Body:
     * {
     *   "username": "john_doe",
     *   "password": "password123"
     * }
     * 
     * Response:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "tokenType": "Bearer",
     *   "userId": 1,
     *   "username": "john_doe",
     *   "email": "john@example.com",
     *   "fullName": "John Doe",
     *   "role": "USER",
     *   "message": "Authentication successful"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    /**
     * Register admin user (for initial setup)
     * 
     * POST /api/auth/register-admin
     * 
     * Note: In production, this endpoint should be protected or removed
     * after initial admin creation.
     */
    @PostMapping("/register-admin")
    public ResponseEntity<ApiResponse<AuthResponse>> registerAdmin(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.registerAdmin(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Admin registered successfully"));
    }
}
