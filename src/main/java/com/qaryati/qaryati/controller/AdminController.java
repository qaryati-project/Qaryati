
package com.qaryati.qaryati.controller;

import com.qaryati.qaryati.enums.Role;
import com.qaryati.qaryati.service.AdminService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PutMapping("/{userId}/role")
    public ResponseEntity<Map<String, Object>> changeUserRole(
            @PathVariable Long userId,
            @RequestBody ChangeRoleRequest request,
            Authentication authentication) {

        var updatedUser = adminService.changeUserRole(
                userId,
                request.role(),
                authentication
        );

        return ResponseEntity.ok(Map.of(
                "id", updatedUser.getId(),
                "username", updatedUser.getUsername(),
                "role", updatedUser.getRole().name()
        ));
    }

    public record ChangeRoleRequest(Role role) {
    }
}
