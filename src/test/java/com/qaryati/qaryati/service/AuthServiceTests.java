
package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.User;
import com.qaryati.qaryati.exception.InvalidCredentialsException;
import com.qaryati.qaryati.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User(
                "testuser",
                "test@example.com",
                "encoded-password"
        );
    }

    @Test
    void registerShouldEncodePasswordAndSaveUser() {
        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.empty());

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("plain-password"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenReturn(testUser);

        User result = authService.register(
                "testuser",
                "test@example.com",
                "plain-password"
        );

        assertEquals("testuser", result.getUsername());

        verify(passwordEncoder).encode("plain-password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void loginShouldReturnUserWhenPasswordIsCorrect() {
        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(testUser));

        when(passwordEncoder.matches(
                "correct-password",
                "encoded-password"
        )).thenReturn(true);

        User result = authService.login(
                "testuser",
                "correct-password"
        );

        assertEquals("testuser", result.getUsername());
    }

    @Test
    void loginShouldRejectIncorrectPassword() {
        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(testUser));

        when(passwordEncoder.matches(
                "wrong-password",
                "encoded-password"
        )).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(
                        "testuser",
                        "wrong-password"
                )
        );
    }

    @Test
    void loginShouldRejectUnknownUsername() {
        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(
                        "unknown",
                        "any-password"
                )
        );

        verify(passwordEncoder, never())
                .matches(anyString(), anyString());
    }
    
@Test
void registerShouldSaveEncodedPassword() {
    when(userRepository.findByUsername("newuser"))
            .thenReturn(Optional.empty());
    when(userRepository.findByEmail("new@example.com"))
            .thenReturn(Optional.empty());
    when(passwordEncoder.encode("plain-password"))
            .thenReturn("hashed-password");

    when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    User result = authService.register(
            "newuser",
            "new@example.com",
            "plain-password"
    );

    assertEquals("hashed-password", result.getPassword());
    assertNotEquals("plain-password", result.getPassword());
}


@Test
void registerShouldAssignUserRoleByDefault() {
    when(userRepository.findByUsername("newuser"))
            .thenReturn(Optional.empty());

    when(userRepository.findByEmail("new@example.com"))
            .thenReturn(Optional.empty());

    when(passwordEncoder.encode("plain-password"))
            .thenReturn("hashed-password");

    when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    User result = authService.register(
            "newuser",
            "new@example.com",
            "plain-password"
    );

    assertEquals(
            com.qaryati.qaryati.enums.Role.USER,
            result.getRole()
    );
}


}
