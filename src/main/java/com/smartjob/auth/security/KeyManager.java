package com.smartjob.auth.security;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.UUID;

/**
 * KeyManager is responsible for providing the current asymmetric key pair used to sign JWTs.
 *
 * This in-memory implementation generates a single RSA key pair at startup and assigns it a unique key ID (kid).
 * - The private key is used by JwtUtil to sign tokens (RS256).
 * - The public key (and kid) can be exposed via JWKS so other services can validate tokens.
 *
 * Note:
 * For production, consider loading keys from AWS KMS/Secrets Manager and implementing key rotation.
 */
@Component
public class KeyManager {

    @Getter
    private final String currentKeyId;

    @Getter
    private final KeyPair currentKeyPair;

    @Getter
    private final Instant generatedAt;

    public KeyManager() {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            this.currentKeyPair = kpg.generateKeyPair();
            this.currentKeyId = UUID.randomUUID().toString();
            this.generatedAt = Instant.now();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to initialize RSA KeyPair", e);
        }
    }
}
