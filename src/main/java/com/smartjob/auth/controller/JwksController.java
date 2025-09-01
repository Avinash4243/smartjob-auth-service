package com.smartjob.auth.controller;

import com.smartjob.auth.security.KeyManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Exposes a JWKS (JSON Web Key Set) endpoint at /.well-known/jwks.json.
 *
 * What is JWKS?
 * - A standard JSON format describing public keys (RFC 7517).
 * - Other services (Java/Node/any language) fetch this to validate JWTs we sign.
 *
 * Why it's needed:
 * - We sign tokens with a private key (kept secret in this service).
 * - Verifiers only need our public key. Publishing it as JWKS lets them verify without calling us each time.
 *
 * How it works here:
 * - KeyManager holds the current RSA key pair and a key ID (kid).
 * - We convert the RSA public key into "n" (modulus) and "e" (exponent) Base64URL form.
 * - We publish a "keys" array with a single JWK entry (kty=RSA, alg=RS256, use=sig, kid, n, e).
 */
@RestController
@RequiredArgsConstructor
public class JwksController {

    private final KeyManager keyManager;

    /**
     * Returns the current set of public keys for verifying RS256 JWTs.
     * Libraries like Spring Security and node-jose/jwks-rsa can auto-load this URL.
     */
    @GetMapping(value = "/.well-known/jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> jwks() {
        // Extract current RSA public key and its ID
        RSAPublicKey publicKey = (RSAPublicKey) keyManager.getCurrentKeyPair().getPublic();
        String kid = keyManager.getCurrentKeyId();

        // Convert RSA parameters to Base64URL per JWKS spec
        String n = toBase64Url(publicKey.getModulus());
        String e = toBase64Url(publicKey.getPublicExponent());

        // Single RSA key entry. For rotation, you'll return multiple entries here.
        Map<String, String> jwk = Map.of(
                "kty", "RSA",    // key type
                "use", "sig",    // intended use: signature verification
                "alg", "RS256",  // algorithm
                "kid", kid,      // key identifier: matches JWT header "kid"
                "n", n,          // modulus
                "e", e           // exponent
        );

        return Map.of("keys", List.of(jwk));
    }

    /**
     * Convert BigInteger to Base64URL string without sign bit.
     */
    private static String toBase64Url(BigInteger bigInt) {
        byte[] bytes = unsignedBigIntBytes(bigInt);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * BigInteger.toByteArray() returns two's complement; strip leading zero if present to get unsigned bytes.
     */
    private static byte[] unsignedBigIntBytes(BigInteger bigInt) {
        byte[] bytes = bigInt.toByteArray();
        if (bytes.length > 1 && bytes[0] == 0) {
            byte[] trimmed = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, trimmed, 0, trimmed.length);
            return trimmed;
        }
        return bytes;
    }
}
