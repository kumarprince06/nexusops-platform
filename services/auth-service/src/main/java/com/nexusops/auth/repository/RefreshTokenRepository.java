package com.nexusops.auth.repository;

import com.nexusops.auth.entity.RefreshToken;
import com.nexusops.auth.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for RefreshToken management, fully optimized for security state operations.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    /**
     * Finds a refresh token by token string, loading its owner to prevent N+1 query.
     */
    @EntityGraph(attributePaths = {"user"})
    Optional<RefreshToken> findByToken(String token);

    /**
     * Soft deletes and revokes all refresh tokens belonging to a user (used during logout or security resets).
     */
    @Modifying
    @Query("UPDATE RefreshToken r SET r.isDeleted = true, r.revoked = true WHERE r.user = :user AND r.isDeleted = false")
    void revokeAllUserTokens(User user);
}
