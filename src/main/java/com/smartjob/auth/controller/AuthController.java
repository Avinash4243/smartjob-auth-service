package com.smartjob.auth.controller;


import com.smartjob.auth.dto.AuthRequest;
import com.smartjob.auth.dto.AuthResponse;
import com.smartjob.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Public authentication endpoints.
 *
 * Endpoints:
 * - POST /api/auth/register: Create a new user account. Returns a success message on completion.
 * - POST /api/auth/login: Authenticate with username/password. Returns a JWT access token.
 *
 * Client usage (typical flow):
 * 1) Register (once) with username and password.
 * 2) Log in with the same credentials to receive a JWT.
 * 3) Include the JWT in the Authorization header for protected endpoints: "Authorization: Bearer <token>".
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user with username and password.
     * In a production system you would validate inputs and maybe send a verification email.
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    /**
     * Authenticate the user and return a JWT if credentials are valid.
     * The token is typically used as a Bearer token in subsequent requests.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
