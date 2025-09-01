package com.smartjob.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Central Spring Security configuration for the Auth service.
 *
 * Key ideas:
 * - Stateless API: We disable sessions and CSRF because JWTs are sent on every request.
 * - Public endpoints: /api/auth/** (register/login) and the JWKS endpoint are open.
 * - Everything else requires authentication (a valid JWT).
 * - CORS is enabled to allow the frontend (and dev tools) to call this API.
 */
@Configuration
public class SecurityConfig {

    /**
     * PasswordEncoder used to hash and verify user passwords.
     *
     * Why hash passwords?
     * - Data breaches happen. Storing raw passwords would expose all user accounts.
     * - One-way hashing stores only a verifier, not the secret itself.
     *
     * Threats this addresses:
     * - Rainbow tables: precomputed hash lookups of common passwords. Unique per-password salts (built into BCrypt)
     *   make precomputed tables useless because the same password hashes differently for each user.
     * - Brute-force/offline cracking: attackers try many guesses against stolen hashes. BCrypt is intentionally slow
     *   and adaptive, raising the cost per guess to slow attackers down.
     *
     * Why BCrypt?
     * - Automatic salting and versioned hash format.
     * - Configurable cost (work factor). Default 10 is a good baseline; consider 12–14 if your latency budget allows.
     * - Far safer than fast, general-purpose hashes (e.g., MD5/SHA-1) which are trivial to brute-force on GPUs.
     *
     * How to use (conceptually):
     * - When registering/updating a password: encode(rawPassword) and store the resulting hash (never store the raw password).
     * - When authenticating: matches(rawPassword, storedHash) to verify.
     * - If you increase the cost factor later, new hashes use it automatically; you can rehash older ones on next login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Defines the HTTP security rules for our API.
     * - CSRF: disabled for stateless token-based APIs.
     * - CORS: enabled; policy is provided by corsConfigurationSource().
     * - Sessions: STATELESS to avoid server-side session storage.
     * - Authorization: explicitly permit auth and JWKS endpoints, protect the rest.
     * - Basic/Form login: disabled because we use JWTs, not browser logins.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> {}) // use CorsConfigurationSource bean below
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/.well-known/jwks.json").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable);
        return http.build();
    }

    /**
     * Provides the CORS configuration used by Spring Security.
     *
     * What this does:
     * - Allows requests from any origin in development using allowedOriginPatterns("*").
     * - Permits common HTTP methods and headers required for typical REST + JWT flows.
     * - Exposes the Authorization header so clients can read it from responses if needed.
     * - Disables credentials when using wildcard origins (required by browsers).
     * - Caches preflight (OPTIONS) responses for 1 hour to reduce latency.
     *
     * Production guidance:
     * - Replace "*" with explicit frontend origins (e.g., https://app.smartjob.com).
     * - If you need cookies (httpOnly) for auth, set allowCredentials(true)
     *   AND use explicit origins instead of "*".
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // DEV: allow all origins without credentials. Tighten in production.
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        // Register the configuration for all paths.
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
