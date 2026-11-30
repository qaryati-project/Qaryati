package com.qaryati.qaryati.service;

import com.qaryati.qaryati.entity.User;
import com.qaryati.qaryati.enums.Role;
import com.qaryati.qaryati.repository.UserRepository;
import com.qaryati.qaryati.repository.AuditLogRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AdminServiceTests {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void userCannotChangeRoles() {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "regular_user",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_USER")
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        try {
            assertThrows(
                    AccessDeniedException.class,
                    () -> adminService.changeUserRole(
                            1L,
                            Role.EDITOR,
                            authentication
                    )
            );
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void adminCannotChangeOwnRole() {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "admin_self_role_test",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        try {
            User admin = new User(
                    "admin_self_role_test",
                    "admin-own-role-test@example.com",
                    "encoded-password"
            );

            admin.setRole(Role.ADMIN);
            admin = userRepository.saveAndFlush(admin);

            Long adminId = admin.getId();

            assertThrows(
                    IllegalArgumentException.class,
                    () -> adminService.changeUserRole(
                            adminId,
                            Role.EDITOR,
                            authentication
                    )
            );

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void adminCannotAssignAdminRole() {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "admin_role_assignment_test",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        try {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> adminService.changeUserRole(
                            1L,
                            Role.ADMIN,
                            authentication
                    )
            );
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void adminCanChangeUserRoleToEditor() {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "admin_role_change_test",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        try {
            User user = new User(
                    "role_change_target_test",
                    "role-change-target@example.com",
                    "encoded-password"
            );

            user.setRole(Role.USER);
            user = userRepository.saveAndFlush(user);

            Long userId = user.getId();

            adminService.changeUserRole(
                    userId,
                    Role.EDITOR,
                    authentication
            );

            userRepository.flush();

            User updatedUser = userRepository.findById(userId)
                    .orElseThrow();

            assertEquals(Role.EDITOR, updatedUser.getRole());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void adminCanChangeUserRoleToVerifier() {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "admin_verifier_test",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        try {
            User user = new User(
                    "verifier_target_test",
                    "verifier-target@example.com",
                    "encoded-password"
            );

            user.setRole(Role.USER);
            user = userRepository.saveAndFlush(user);

            Long userId = user.getId();

            adminService.changeUserRole(
                    userId,
                    Role.VERIFIER,
                    authentication
            );

            userRepository.flush();

            User updatedUser = userRepository.findById(userId)
                    .orElseThrow();

            assertEquals(Role.VERIFIER, updatedUser.getRole());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void roleChangeShouldCreateAuditLog() {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "audit_admin_test",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        try {
            User user = new User(
                    "audit_target_test",
                    "audit-target@example.com",
                    "encoded-password"
            );

            user = userRepository.saveAndFlush(user);

            Long userId = user.getId();

            adminService.changeUserRole(
                    userId,
                    Role.EDITOR,
                    authentication
            );

            auditLogRepository.flush();

            var logs = auditLogRepository
                    .findByEntityTypeAndEntityId(
                            "USER",
                            userId,
                            PageRequest.of(0, 10)
                    );

            assertEquals(1L, logs.getTotalElements());

            var log = logs.getContent().get(0);

            assertEquals("USER", log.getEntityType());
            assertEquals(userId, log.getEntityId());
            assertEquals("ROLE_CHANGED", log.getAction());
            assertEquals("audit_admin_test", log.getPerformedBy());
            assertEquals(
                    "Role changed from USER to EDITOR",
                    log.getDetails()
            );

            assertNotNull(log.getPerformedAt());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}