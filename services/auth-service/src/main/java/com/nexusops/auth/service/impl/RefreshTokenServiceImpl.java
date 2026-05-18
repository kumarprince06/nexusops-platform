package com.nexusops.auth.service.impl;

import com.nexusops.auth.entity.RefreshToken;
import com.nexusops.auth.entity.User;
import com.nexusops.auth.exception.InvalidTokenException;
import com.nexusops.auth.repository.RefreshTokenRepository;
import com.nexusops.auth.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of the RefreshTokenService contract.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshTokenDurationMs;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        log.debug("Creating new RefreshToken for user: {}", user.getEmail());
        
        // Invalidate all existing active user tokens to prevent token leakage and force single-session rules
        refreshTokenRepository.revokeAllUserTokens(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setToken(UUID.randomUUID().toString() + "-" + UUID.randomUUID().toString());
        refreshToken.setRevoked(false);

        RefreshToken savedToken = refreshTokenRepository.save(refreshToken);
        log.info("Successfully issued secure RefreshToken for: {}", user.getEmail());
        return savedToken;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Override
    @Transactional
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            log.warn("RefreshToken is expired: token={} for user={}", token.getToken(), token.getUser().getEmail());
            // Soft delete/revoke immediately
            token.setDeleted(true);
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            throw new InvalidTokenException("Refresh token has expired. Please sign in again.");
        }
        if (token.isRevoked()) {
            log.warn("Revoked RefreshToken usage attempt detected: token={}", token.getToken());
            throw new InvalidTokenException("This refresh token has been revoked.");
        }
        return token;
    }

    @Override
    @Transactional
    public void revokeAllUserTokens(User user) {
        log.debug("Revoking all active refresh tokens for user: {}", user.getEmail());
        refreshTokenRepository.revokeAllUserTokens(user);
        log.info("Successfully bulk revoked all refresh tokens for: {}", user.getEmail());
    }
}
