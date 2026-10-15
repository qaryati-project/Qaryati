
package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.entity.User;
import com.qaryati.qaryati.service.AuthService;
import com.qaryati.qaryati.service.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.qaryati.qaryati.exception.InvalidCredentialsException;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AuthControllerTests {

    @Mock
    private AuthService authService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthController authController;

    @Test
    void registerShouldReturnCreated() {
        User user = new User(
                "testuser",
                "test@example.com",
                "encoded-password"
        );

        when(authService.register(
                "testuser",
                "test@example.com",
                "plain-password"
        )).thenReturn(user);

        AuthController.RegisterRequest request =
                new AuthController.RegisterRequest(
                        "testuser",
                        "test@example.com",
                        "plain-password"
                );

        ResponseEntity<String> response =
                authController.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(
                "User registered successfully: testuser",
                response.getBody()
        );

        verify(authService).register(
                "testuser",
                "test@example.com",
                "plain-password"
        );
    }

    @Test
    void loginShouldReturnJwtToken() {
        User user = new User(
                "testuser",
                "test@example.com",
                "encoded-password"
        );

        when(authService.login("testuser", "correct-password"))
                .thenReturn(user);
        when(jwtService.generateToken("testuser"))
                .thenReturn("mock-jwt-token");

        AuthController.LoginRequest request =
                new AuthController.LoginRequest(
                        "testuser",
                        "correct-password"
                );

        ResponseEntity<String> response =
                authController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("mock-jwt-token", response.getBody());

        verify(authService).login("testuser", "correct-password");
        verify(jwtService).generateToken("testuser");
    }

    @Test
void registerShouldPropagateExceptionWhenRegistrationFails() {
    when(authService.register(
            "testuser",
            "test@example.com",
            "plain-password"
    )).thenThrow(new IllegalArgumentException("Username is already taken"));

    AuthController.RegisterRequest request =
            new AuthController.RegisterRequest(
                    "testuser",
                    "test@example.com",
                    "plain-password"
            );

    assertThrows(
            IllegalArgumentException.class,
            () -> authController.register(request)
    );

    verify(jwtService, never()).generateToken(anyString());
}

@Test
void loginShouldRejectInvalidCredentials() {
    when(authService.login("testuser", "wrong-password"))
            .thenThrow(new InvalidCredentialsException());

    AuthController.LoginRequest request =
            new AuthController.LoginRequest(
                    "testuser",
                    "wrong-password"
            );

    assertThrows(
            InvalidCredentialsException.class,
            () -> authController.login(request)
    );

    verify(jwtService, never()).generateToken(anyString());
}
}
