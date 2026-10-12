
package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.User;
import com.qaryati.qaryati.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String username, String email, String password) {

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException(
                    "Username is already taken");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        User user = new User(
                username,
                email,
                passwordEncoder.encode(password)
        );

        return userRepository.save(user);
    }

@Transactional(readOnly = true)
public User login(String username, String password) {

    User user = userRepository.findByUsername(username)
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "Invalid username or password"));

    if (!passwordEncoder.matches(password, user.getPassword())) {
        throw new IllegalArgumentException(
                "Invalid username or password");
    }

    return user;
}

}
