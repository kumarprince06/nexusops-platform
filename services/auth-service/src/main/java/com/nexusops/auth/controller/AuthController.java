package com.nexusops.auth.controller;

import com.nexusops.auth.dto.ApiResponse;
import com.nexusops.auth.dto.AuthResponse;
import com.nexusops.auth.dto.LoginRequest;
import com.nexusops.auth.dto.RegisterRequest;
import com.nexusops.auth.dto.TokenRefreshRequest;
import com.nexusops.auth.service.AuthService;
import com.nexusops.auth.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller exposing user authentication, token refresh, and registration endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Operations", description = "Endpoints managing user signup, JWT login, token rotation, and secure logout.")
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/v1/auth/register : Registers a new user.
     */
    @PostMapping("/register")
    @Operation(summary = "Register new user profile", description = "Validates details and hashes candidate credentials inside database with requested security permissions.")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        log.info("REST API request to register account: {}", registerRequest.getEmail());
        authService.register(registerRequest);
        return new ResponseEntity<>(ApiResponse.success("User registered successfully", null), HttpStatus.CREATED);
    }

    /**
     * POST /api/v1/auth/login : Authenticates user credentials.
     */
    @PostMapping("/login")
    @Operation(summary = "JWT login credentials swap", description = "Verifies email and password, issuing valid access token and high-security refresh token.")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("REST API request to sign in user: {}", loginRequest.getEmail());
        AuthResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * POST /api/v1/auth/refresh : Exchanges a refresh token.
     */
    @PostMapping("/refresh")
    @Operation(summary = "Session Token Rotation", description = "Trades active refresh token for updated access token and new rotated refresh token.")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody TokenRefreshRequest refreshRequest) {
        log.info("REST API request to refresh token");
        AuthResponse response = authService.refresh(refreshRequest);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }

    /**
     * POST /api/v1/auth/logout : Revokes the session and clears security context.
     */
    @PostMapping("/logout")
    @Operation(summary = "Secure session sign out", description = "Terminates active session, soft-deleting and revoking refresh tokens to block further authorization.")
    public ResponseEntity<ApiResponse<Void>> logout() {
        String email = SecurityUtils.getCurrentUserEmail()
            .orElseThrow(() -> new IllegalStateException("Authentication context empty; cannot terminate session"));
        log.info("REST API request to sign out account: {}", email);
        authService.logout(email);
        return ResponseEntity.ok(ApiResponse.success("Logout successful", null));
    }
}
