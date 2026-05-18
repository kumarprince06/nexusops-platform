package com.nexusops.auth.service.impl;

import com.nexusops.auth.constants.SecurityConstants;
import com.nexusops.auth.dto.AuthResponse;
import com.nexusops.auth.dto.LoginRequest;
import com.nexusops.auth.dto.RegisterRequest;
import com.nexusops.auth.dto.TokenRefreshRequest;
import com.nexusops.auth.entity.RefreshToken;
import com.nexusops.auth.entity.Role;
import com.nexusops.auth.entity.User;
import com.nexusops.auth.exception.DuplicateResourceException;
import com.nexusops.auth.exception.InvalidTokenException;
import com.nexusops.auth.exception.ResourceNotFoundException;
import com.nexusops.auth.repository.RoleRepository;
import com.nexusops.auth.repository.UserRepository;
import com.nexusops.auth.security.CustomUserDetails;
import com.nexusops.auth.security.JwtProvider;
import com.nexusops.auth.service.AuthService;
import com.nexusops.auth.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the AuthService contract.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        log.info("Processing user registration request for email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email {} is already registered", request.getEmail());
            throw new DuplicateResourceException("Email is already registered");
        }

        // Determine user role (defaults to ROLE_USER if unspecified or not found)
        String roleName = SecurityConstants.ROLE_USER;
        if (StringUtils.hasText(request.getRole())) {
            String candidateRole = request.getRole().toUpperCase();
            if (!candidateRole.startsWith("ROLE_")) {
                candidateRole = "ROLE_" + candidateRole;
            }
            if (candidateRole.equals(SecurityConstants.ROLE_ADMIN) ||
                candidateRole.equals(SecurityConstants.ROLE_MANUFACTURER) ||
                candidateRole.equals(SecurityConstants.ROLE_RETAILER) ||
                candidateRole.equals(SecurityConstants.ROLE_USER)) {
                roleName = candidateRole;
            }
        }

        Role role = roleRepository.findByName(roleName)
            .orElseThrow(() -> new ResourceNotFoundException("Target Role (" + request.getRole() + ") not configured in system"));

        User user = new User(request.getEmail(), passwordEncoder.encode(request.getPassword()));
        user.setRoles(Collections.singleton(role));

        userRepository.save(user);
        log.info("Successfully registered user: {} with role: {}", request.getEmail(), roleName);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Processing user login request for email: {}", request.getEmail());

        // Authenticate email and password using standard AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        CustomUserDetails userPrincipal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userPrincipal.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userPrincipal.getUsername()));

        // Generate JWT Access Token and secure DB-backed RefreshToken
        String accessToken = jwtProvider.generateToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        List<String> roles = userPrincipal.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

        log.info("Successfully authenticated user: {} - session active", request.getEmail());
        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken.getToken())
            .tokenType(SecurityConstants.TOKEN_TYPE)
            .email(user.getEmail())
            .roles(roles)
            .build();
    }

    @Override
    @Transactional
    public AuthResponse refresh(TokenRefreshRequest request) {
        log.info("Processing token refresh request");

        RefreshToken token = refreshTokenService.findByToken(request.getRefreshToken())
            .orElseThrow(() -> new InvalidTokenException("Refresh token is not registered"));

        // Validate expiration and revocation state
        refreshTokenService.verifyExpiration(token);

        User user = token.getUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);

        // Generate new Access Token
        String accessToken = jwtProvider.generateToken(userDetails);

        // Rotate the Refresh Token: Invalidate current token and generate a fresh one (RTR pattern)
        RefreshToken rotatedToken = refreshTokenService.createRefreshToken(user);

        List<String> roles = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

        log.info("Successfully rotated token session for user: {}", user.getEmail());
        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(rotatedToken.getToken())
            .tokenType(SecurityConstants.TOKEN_TYPE)
            .email(user.getEmail())
            .roles(roles)
            .build();
    }

    @Override
    @Transactional
    public void logout(String email) {
        log.info("Processing logout request for email: {}", email);

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        // Revoke all issued tokens
        refreshTokenService.revokeAllUserTokens(user);

        // Clear security context manually
        SecurityContextHolder.clearContext();
        log.info("Successfully signed out email: [{}], session cleared", email);
    }
}
