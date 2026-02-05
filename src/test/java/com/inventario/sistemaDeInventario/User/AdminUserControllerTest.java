package com.inventario.sistemaDeInventario.User;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventario.sistemaDeInventario.Config.TestConfig;
import com.inventario.sistemaDeInventario.User.DTO.Request.RequestAdminUserDTO;
import com.inventario.sistemaDeInventario.User.DTO.Request.UpdateUserDTO;
import com.inventario.sistemaDeInventario.User.Model.RoleEntity;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.RoleRepository;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;


@SpringBootTest // levanta todo Spring (seguridad, JPA, beans reales)
@ActiveProfiles("test")
@AutoConfigureMockMvc // probás el endpoint real sin levantar Tomcat
@Transactional // rollback automático → tests aislados
@Import(TestConfig.class) // ← Importas la configuración
public class AdminUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Variables de instancia
    private UserEntity user;
    private RoleEntity adminRole;

    @BeforeEach
    void setUp() {
        // Obtenemos el usuario del data.sql
        user = userRepository.findByUsername("usuario1")
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado en data.sql"));

        // Creamos el rol ADMIN si no existe
        adminRole = roleRepository.findByRoleName("ROLE_ADMIN")
                .orElseGet(() -> {
                    RoleEntity role = new RoleEntity();
                    role.setRoleName("ROLE_ADMIN");
                    return roleRepository.save(role);
                });
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_create_user() throws Exception {
        RequestAdminUserDTO dto = new RequestAdminUserDTO();
        dto.setUsername("usuario2");
        dto.setPassword("password1");
        dto.setRole(List.of("ROLE_ADMIN"));

        mockMvc.perform(post("/admin/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_user_notFound() throws Exception {
        RequestAdminUserDTO dto = new RequestAdminUserDTO();
        dto.setUsername("usuario4");
        dto.setPassword("password1");
        dto.setRole(List.of("ROLE_RANDOM"));

        mockMvc.perform(post("/admin/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_delete_user() throws Exception {
        mockMvc.perform(delete("/admin/del/{id}", user.getId()))
                .andExpect(status().isNoContent());

        // Verificamos que el usuario fue eliminado
        assertFalse(userRepository.findById(user.getId()).isPresent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_user_notFound() throws Exception {
        // Usamos un ID que no existe
        Long nonExistentId = 999L;

        mockMvc.perform(delete("/admin/del/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "usuario1", roles = {"USER", "ADMIN"})
    void user_can_edit_profile() throws Exception {
        UpdateUserDTO dto = new UpdateUserDTO("usuario12");

        mockMvc.perform(patch("/user/editProfile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_search_users() throws Exception {
        mockMvc.perform(get("/admin/search?username=usuario&page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].username").value("usuario1"));
    }
}

