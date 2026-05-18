package com.nexusops.auth.service;

import com.nexusops.auth.entity.RefreshToken;
import com.nexusops.auth.entity.User;

import java.util.Optional;

/**
 * Service interface managing the lifecycle of RefreshTokens.
 */
public interface RefreshTokenService {

    /**
     * Generates a new cryptographically secure RefreshToken for the user.
     */
    RefreshToken createRefreshToken(User user);

    /**
     * Checks if a refresh token has expired. If expired, deletes it and throws an exception.
     */
    RefreshToken verifyExpiration(RefreshToken token);

    /**
     * Finds a refresh token in the database.
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Revokes (soft-deletes) all active refresh tokens belonging to the given user.
     */
    void revokeAllUserTokens(User user);
}
