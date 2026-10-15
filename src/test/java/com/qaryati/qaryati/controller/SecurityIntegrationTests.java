
package com.qaryati.qaryati.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.qaryati.qaryati.entity.User;
import com.qaryati.qaryati.repository.UserRepository;
import com.qaryati.qaryati.service.JwtService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
private UserRepository userRepository;

@Autowired
private JwtService jwtService;

    @Test
    void protectedEndpointShouldRejectRequestWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/test"))
                .andExpect(status().isUnauthorized());
    }

    @Test
void protectedEndpointShouldRejectInvalidJwt() throws Exception {
    mockMvc.perform(get("/api/test")
                    .header("Authorization", "Bearer invalid-token"))
            .andExpect(status().isUnauthorized());
}

@Test
@Transactional
void editorShouldNotBeAllowedToApproveVillage() throws Exception {
    String uniqueId = UUID.randomUUID().toString();

    User editor = new User(
            "editor_" + uniqueId,
            "editor_" + uniqueId + "@example.com",
            "encoded-test-password"
    );

    userRepository.saveAndFlush(editor);

    String token = jwtService.generateToken(editor.getUsername());

    mockMvc.perform(post("/api/v1/villages/1/approve")
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
}

@Test
void registerShouldRejectInvalidEmail() throws Exception {
    String invalidRequest = """
            {
                "username": "testuser",
                "email": "invalid-email",
                "password": "password123"
            }
            """;

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidRequest))
            .andExpect(status().isBadRequest());
     }

     @Test
void registerShouldRejectShortPassword() throws Exception {
    String invalidRequest = """
            {
                "username": "testuser",
                "email": "test@example.com",
                "password": "123"
            }
            """;

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidRequest))
           .andExpect(status().isBadRequest())
.andExpect(jsonPath("$.error").value("Password must be at least 8 characters"));
   }

@Test
void unknownAuthEndpointShouldRequireAuthentication() throws Exception {
    mockMvc.perform(get("/api/auth/profile"))
            .andExpect(status().isUnauthorized());
   }
}
