package com.dev.userhub.controller;

import com.dev.userhub.dto.AdminStatsDto;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("AdminApiController — tests de integración")
class AdminApiControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private UserService userService;

    private MockMvc mockMvc;
    private UserResponseDto userDto;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        userDto = new UserResponseDto();
        userDto.setId(1L);
        userDto.setUsername("juan");
        userDto.setEmail("juan@test.com");
        userDto.setFirstName("Juan");
        userDto.setLastName("Pérez");
        userDto.setRole(Role.USER);
    }

    // ─── GET /api/admin/stats ──────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/admin/stats → 200 con rol ADMIN")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getStats_returns200_withAdminRole() throws Exception {
        when(userService.getStats()).thenReturn(new AdminStatsDto(10L, 3L));

        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(10))
                .andExpect(jsonPath("$.usersThisMonth").value(3));
    }

    @Test
    @DisplayName("GET /api/admin/stats → 403 con rol USER")
    @WithMockUser(username = "user", roles = "USER")
    void getStats_returns403_withUserRole() throws Exception {
        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isForbidden());
    }

    // ─── GET /api/admin/users ──────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/admin/users → 200 con lista de usuarios")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getAllUsers_returns200_withAdminRole() throws Exception {
        when(userService.findAll()).thenReturn(List.of(userDto));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("juan"));
    }

    // ─── GET /api/admin/users/{id} ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/admin/users/{id} → 200 cuando el usuario existe")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getUser_returns200_whenExists() throws Exception {
        when(userService.findById(1L)).thenReturn(userDto);

        mockMvc.perform(get("/api/admin/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("juan"));
    }

    // ─── POST /api/admin/users ─────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/admin/users → 201 con datos válidos")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void createUser_returns201_withValidData() throws Exception {
        when(userService.createUser(any())).thenReturn(userDto);

        String body = """
                {
                    "username": "nuevo",
                    "email": "nuevo@test.com",
                    "password": "secreto123",
                    "firstName": "Nuevo",
                    "lastName": "Usuario",
                    "role": "USER"
                }
                """;

        mockMvc.perform(post("/api/admin/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("juan"));
    }

    @Test
    @DisplayName("POST /api/admin/users → 400 con datos inválidos")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void createUser_returns400_withInvalidData() throws Exception {
        String body = """
                {
                    "username": "",
                    "email": "no-es-email",
                    "password": "123"
                }
                """;

        mockMvc.perform(post("/api/admin/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // ─── PATCH /api/admin/users/{id}/ban ──────────────────────────────────────

    @Test
    @DisplayName("PATCH /api/admin/users/{id}/ban → 200 alterna el estado del usuario")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void toggleBan_returns200_withAdminRole() throws Exception {
        UserResponseDto banned = new UserResponseDto();
        banned.setId(1L);
        banned.setUsername("juan");
        banned.setEmail("juan@test.com");
        banned.setFirstName("Juan");
        banned.setLastName("Pérez");
        banned.setRole(Role.USER);
        banned.setEnabled(false);

        when(userService.toggleBan(1L)).thenReturn(banned);

        mockMvc.perform(patch("/api/admin/users/1/ban").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));
    }

    // ─── DELETE /api/admin/users/{id} ─────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/admin/users/{id} → 204 al eliminar")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deleteUser_returns204() throws Exception {
        mockMvc.perform(delete("/api/admin/users/1").with(csrf()))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }
}
