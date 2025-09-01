package com.smartjob.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the SmartJob Authentication Service.
 *
 * What this service does:
 * - Registers users and authenticates credentials.
 * - Issues JWT access tokens signed with the service's private key.
 * - Publishes a JWKS endpoint with the public key so other services can validate tokens.
 */
@SpringBootApplication
public class AuthenticationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthenticationServiceApplication.class, args);
    }
}
