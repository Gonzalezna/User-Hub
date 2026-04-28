package com.dev.userhub.controller;

import com.dev.userhub.dto.UserResponseDto;
import com.dev.userhub.enums.Role;
import com.dev.userhub.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("UserApiController — tests de integración")
class UserApiControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private UserService userService;

    private MockMvc mockMvc;
    private UserResponseDto responseDto;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        responseDto = new UserResponseDto();
        responseDto.setId(1L);
        responseDto.setUsername("user");
        responseDto.setEmail("user@test.com");
        responseDto.setFirstName("Test");
        responseDto.setLastName("User");
        responseDto.setRole(Role.USER);
    }

    // ─── GET /api/users/me ─────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/users/me → 200 con datos del usuario autenticado")
    @WithMockUser(username = "user", roles = "USER")
    void getMyProfile_returns200_whenAuthenticated() throws Exception {
        when(userService.findByUsername("user")).thenReturn(responseDto);

        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.email").value("user@test.com"));
    }

    @Test
    @DisplayName("GET /api/users/me → 401 sin autenticación")
    void getMyProfile_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    // ─── PUT /api/users/me ─────────────────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/users/me → 200 con datos válidos")
    @WithMockUser(username = "user", roles = "USER")
    void updateMyProfile_returns200_withValidData() throws Exception {
        when(userService.findByUsername("user")).thenReturn(responseDto);
        when(userService.updateUser(eq(1L), any())).thenReturn(responseDto);

        String body = """
                {
                    "firstName": "Nuevo",
                    "lastName": "Apellido",
                    "email": "user@test.com",
                    "newPassword": ""
                }
                """;

        mockMvc.perform(put("/api/users/me")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"));
    }

    @Test
    @DisplayName("PUT /api/users/me → 400 con datos inválidos")
    @WithMockUser(username = "user", roles = "USER")
    void updateMyProfile_returns400_withInvalidData() throws Exception {
        String body = """
                {
                    "firstName": "",
                    "lastName": "",
                    "email": "no-es-un-email",
                    "newPassword": ""
                }
                """;

        mockMvc.perform(put("/api/users/me")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // ─── DELETE /api/users/me ──────────────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/users/me → 204 al eliminar la cuenta")
    @WithMockUser(username = "user", roles = "USER")
    void deleteMyAccount_returns204() throws Exception {
        when(userService.findByUsername("user")).thenReturn(responseDto);

        mockMvc.perform(delete("/api/users/me").with(csrf()))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }
}
