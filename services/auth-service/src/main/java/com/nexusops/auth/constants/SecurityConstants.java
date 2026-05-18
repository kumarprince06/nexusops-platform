package com.nexusops.auth.constants;

/**
 * Standard security constants for the NexusOps platform.
 */
public final class SecurityConstants {

    private SecurityConstants() {
        throw new UnsupportedOperationException("Utility class; cannot be instantiated");
    }

    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String TOKEN_TYPE = "Bearer";

    // System Core Roles
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_MANUFACTURER = "ROLE_MANUFACTURER";
    public static final String ROLE_RETAILER = "ROLE_RETAILER";
    public static final String ROLE_USER = "ROLE_USER";

    // Public Endpoint Whitelist
    public static final String[] PUBLIC_URLS = {
        "/api/v1/auth/register",
        "/api/v1/auth/login",
        "/api/v1/auth/refresh",
        "/api/v1/auth/logout",
        "/actuator/health",
        "/actuator/info",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/swagger-ui.html"
    };
}
