package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.entity.User;
import com.qaryati.qaryati.service.AuthService;
import com.qaryati.qaryati.service.JwtService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request) {

        User user = authService.register(
                request.username(),
                request.email(),
                request.password()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully: " + user.getUsername());
    }

    public record RegisterRequest(
            @NotBlank
            String username,

            @NotBlank
            @Email
            String email,

            @NotBlank
            @Size(min = 8, message = "Password must be at least 8 characters")
            String password
    ) {}

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @Valid @RequestBody LoginRequest request) {

        User user = authService.login(
                request.username(),
                request.password()
        );

        String token = jwtService.generateToken(user.getUsername());

        return ResponseEntity.ok(token);
    }

    public record LoginRequest(
            @NotBlank
            String username,

            @NotBlank
            String password
    ) {}
}