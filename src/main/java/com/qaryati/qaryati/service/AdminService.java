
package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.User;
import com.qaryati.qaryati.enums.Role;
import com.qaryati.qaryati.repository.UserRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public User changeUserRole(
            Long userId,
            Role newRole,
            Authentication authentication) {

        if (newRole == null || newRole == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Invalid role assignment"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"
                        )
                );

        if (user.getUsername().equals(authentication.getName())) {
            throw new IllegalArgumentException(
                    "You cannot change your own role"
            );
        }

        user.setRole(newRole);

        return userRepository.save(user);
    }
}
