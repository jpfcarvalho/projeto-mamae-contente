package com.projeto.mamaecontente.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.mamaecontente.config.KeycloakRoleConverter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = AdminUserController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                OAuth2ResourceServerAutoConfiguration.class
        })
class AdminUserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private AdminUserService service;
    @MockitoBean private KeycloakRoleConverter keycloakRoleConverter;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listUsers_shouldReturn200() throws Exception {
        UserDTO user = new UserDTO();
        user.setId("1");
        user.setUsername("admin");
        when(service.listUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("admin"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_shouldReturn200() throws Exception {
        UserDTO created = new UserDTO();
        created.setId("2");
        created.setUsername("novo");
        when(service.createUser(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(created);

        String body = """
            {"username":"novo","email":"novo@test.com","firstName":"Novo","lastName":"User","password":"pass123"}
        """;

        mockMvc.perform(post("/api/admin/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("novo"));
    }
}
