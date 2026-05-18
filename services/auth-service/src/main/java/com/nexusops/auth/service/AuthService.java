package com.nexusops.auth.service;

import com.nexusops.auth.dto.AuthResponse;
import com.nexusops.auth.dto.LoginRequest;
import com.nexusops.auth.dto.RegisterRequest;
import com.nexusops.auth.dto.TokenRefreshRequest;

/**
 * Service interface managing core platform Authentication workflows.
 */
public interface AuthService {

    /**
     * Registers a new user inside the database, hashing their password.
     */
    void register(RegisterRequest registerRequest);

    /**
     * Authenticates login credentials, returning active JWT and RefreshToken payload.
     */
    AuthResponse login(LoginRequest loginRequest);

    /**
     * Exchanges a valid RefreshToken for a brand-new access token and refresh token combo.
     */
    AuthResponse refresh(TokenRefreshRequest tokenRefreshRequest);

    /**
     * Logs the current operator out and invalidates their refresh tokens.
     */
    void logout(String email);
}
