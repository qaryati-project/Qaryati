package com.qaryati.qaryati.controller;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.qaryati.qaryati.service.VillageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.http.MediaType;


@WebMvcTest(VillageController.class)



class VillageControllerValidationTests {



    @MockitoBean
private VillageService villageService;


@Autowired
private MockMvc mockMvc;

@Test
    @org.springframework.security.test.context.support.WithMockUser(roles = "EDITOR")
    void shouldRejectBlankArabicVillageName() throws Exception {
        mockMvc.perform(post("/api/v1/villages")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "nameAr": "",
                            "slug": "test-village"
                        }
                        """))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest());
    }
    @Test
    @org.springframework.security.test.context.support.WithMockUser(roles = "EDITOR")
    void shouldRejectBlankVillageSlug() throws Exception {
        mockMvc.perform(post("/api/v1/villages")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "nameAr": "Test Village",
                            "slug": ""
                        }
                        """))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest());
    }
    @Test
    @org.springframework.security.test.context.support.WithMockUser(roles = "EDITOR")
    void shouldRejectInvalidLatitude() throws Exception {
        mockMvc.perform(post("/api/v1/villages")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "nameAr": "Test Village",
                            "slug": "test-latitude",
                            "latitude": 100
                        }
                        """))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest());
    }
}
