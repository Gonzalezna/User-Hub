package com.dev.userhub.security;

import com.dev.userhub.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Reglas de seguridad — Spring Security")
class SecurityRulesTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    // ─── Endpoints públicos ────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /login → accesible sin autenticación")
    void login_isPublic() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /register → accesible sin autenticación")
    void register_isPublic() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
    }

    // ─── Redirección cuando no hay sesión ─────────────────────────────────────

    @Test
    @DisplayName("GET /profile → redirige al login si no hay sesión")
    void profile_redirectsToLogin_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("GET /admin/dashboard → redirige al login si no hay sesión")
    void adminDashboard_redirectsToLogin_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // ─── Rol incorrecto → redirige a login (comportamiento web) ───────────────

    @Test
    @DisplayName("GET /admin/dashboard con rol USER → redirige a /login?error")
    @WithMockUser(username = "user", roles = "USER")
    void adminDashboard_redirectsToLogin_forUserRole() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    // ─── API sin autenticación → 401 JSON ─────────────────────────────────────

    @Test
    @DisplayName("GET /api/users/me sin sesión → 401 JSON")
    void apiProfile_returns401Json_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }

    @Test
    @DisplayName("GET /api/admin/users sin sesión → 401 JSON")
    void apiAdminUsers_returns401Json_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }

    // ─── API con rol incorrecto → 403 JSON ────────────────────────────────────

    @Test
    @DisplayName("GET /api/admin/users con rol USER → 403 JSON")
    @WithMockUser(username = "user", roles = "USER")
    void apiAdminUsers_returns403Json_forUserRole() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }

    @Test
    @DisplayName("GET /api/admin/stats con rol USER → 403 JSON")
    @WithMockUser(username = "user", roles = "USER")
    void apiAdminStats_returns403Json_forUserRole() throws Exception {
        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }
}
