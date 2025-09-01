package com.smartjob.auth.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

/**
 * JwtUtil creates signed JWT access tokens using the current RSA private key from KeyManager.
 *
 * Why JWT (and RS256)?
 * - JWTs allow stateless authentication: every request carries its own proof (the token).
 * - RS256 uses an asymmetric key pair: the Auth service signs with a private key and other services verify with the public key.
 *   This is safer for microservices because you don't share a symmetric secret across services.
 *
 * What this class does:
 * - Builds a token with standard claims (sub, iss, iat, exp).
 * - Signs it with RS256.
 * - Adds a 'kid' header so verifiers can find the correct public key from your JWKS endpoint.
 *
 * Example:
 *   String token = jwtUtil.generateToken("alice", Map.of("roles", List.of("ROLE_USER")));
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final KeyManager keyManager;

    // Tune as needed or externalize to configuration properties
    private static final String ISSUER = "smartjob-auth";
    private static final Duration ACCESS_TOKEN_TTL = Duration.ofMinutes(15);

    /**
     * Generate a token with no additional custom claims.
     */
    public String generateToken(String subject) {
        return generateToken(subject, Map.of());
    }

    /**
     * Generate a token for the given subject and custom claims.
     * @param subject Typically a stable user identifier (user ID or username).
     * @param claims  Additional claims to embed in the token payload.
     * @return a compact JWT string signed with RS256.
     */
    public String generateToken(String subject, Map<String, Object> claims) {
        Instant now = Instant.now();
        Instant exp = now.plus(ACCESS_TOKEN_TTL);

        // Obtain the RSA private key generated/managed by KeyManager.
        PrivateKey privateKey = keyManager.getCurrentKeyPair().getPrivate();

        return Jwts.builder()
                // Include the key ID so verifiers can select the corresponding public key in JWKS.
                .setHeaderParam("kid", keyManager.getCurrentKeyId())
                // Custom claims (e.g., roles/scopes) go here.
                .setClaims(claims)
                // Standard claims:
                .setSubject(subject)            // "sub": who the token is about
                .setIssuer(ISSUER)              // "iss": who issued the token
                .setIssuedAt(Date.from(now))    // "iat": when it was issued
                .setExpiration(Date.from(exp))  // "exp": when it expires
                // RS256 signature using our private key.
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
