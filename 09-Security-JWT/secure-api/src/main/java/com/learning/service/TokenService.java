package com.learning.service;

import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * TokenService is responsible for generating and validating JWT tokens.
 */
@ApplicationScoped
public class TokenService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TokenService.class);

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    @ConfigProperty(name = "smallrye.jwt.sign.key.location", defaultValue = "none")
    String signKeyLocation;

    private static final long TOKEN_EXPIRATION_SECONDS = 3600; // 1 hour
    private static final String BEARER_PREFIX = "Bearer ";

    @Inject
    SecurityIdentity securityIdentity;

    /**
     * Generates a JWT token for the given username and roles.
     *
     * @param username the username
     * @param roles the user roles
     * @return the generated JWT token
     */
    public String generateToken(String username, Set<String> roles) {
        LOGGER.info("Generating JWT token for user: {}", username);

        try {
            Instant now = Instant.now();
            Instant expiresAt = now.plus(Duration.ofSeconds(TOKEN_EXPIRATION_SECONDS));

            String token = Jwt.issuer(issuer)
                    .subject(username)
                    .issuedAt(now)
                    .expiresAt(expiresAt)
                    .groups(roles)
                    .claim("username", username)
                    .sign();

            LOGGER.info("JWT token generated successfully for user: {}", username);
            return token;
        } catch (Exception e) {
            LOGGER.error("Failed to generate JWT token for user: {}", username, e);
            throw new RuntimeException("Failed to generate token", e);
        }
    }

    /**
     * Generates a JWT token for the authenticated user.
     *
     * @return the generated JWT token
     */
    public String generateTokenForCurrentUser() {
        String username = securityIdentity.getPrincipal().getName();
        Set<String> roles = new HashSet<>(securityIdentity.getRoles());
        return generateToken(username, roles);
    }

    /**
     * Gets the token expiration time in seconds.
     *
     * @return the token expiration time
     */
    public long getTokenExpirationSeconds() {
        return TOKEN_EXPIRATION_SECONDS;
    }

    /**
     * Extracts the bearer token from the Authorization header.
     *
     * @param authorizationHeader the Authorization header value
     * @return the token without the "Bearer " prefix, or null if invalid
     */
    public String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            return authorizationHeader.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    /**
     * Validates if the token format is correct.
     *
     * @param token the token to validate
     * @return true if the token format is valid
     */
    public boolean isValidTokenFormat(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        // JWT tokens have 3 parts separated by dots
        String[] parts = token.split("\\.");
        return parts.length == 3;
    }
}