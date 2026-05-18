package com.nexusops.auth.repository;

import com.nexusops.auth.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for User management, fully optimized to prevent N+1 queries.
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Finds a user by email, fetching all roles and permissions in a single DB roundtrip.
     */
    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user already exists with the given email.
     */
    boolean existsByEmail(String email);
}
