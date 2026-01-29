package com.inventario.sistemaDeInventario.User;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
public class AdminUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void createUserEntityTest(){
        UserEntity user = new UserEntity();
        user.setUsername("usuario1"); // El mismo que vamos a usar en @WithMockUser
        user.setPassword("password");
        userRepository.save(user);

        RoleEntity role = new RoleEntity();
        role.setRoleName("ROLE_ADMIN");
        roleRepository.save(role);
    }

    @Test
    @WithMockUser(roles = "ADMIN") // Simulamos que el usuario autenticado tiene el rol "ADMIN"
    void admin_can_create_user() throws Exception{
        RequestAdminUserDTO dto = new RequestAdminUserDTO();
        dto.setUsername("usuario2");
        dto.setPassword("password1");
        dto.setRole(List.of("ROLE_ADMIN"));

        ObjectMapper mapper = new ObjectMapper();

        mockMvc.perform(post("/admin/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN") // Simulamos que el usuario autenticado tiene el rol "ADMIN"
    void create_user_notFound() throws Exception{
        RequestAdminUserDTO dto = new RequestAdminUserDTO();
        dto.setUsername("usuario4");
        dto.setPassword("password1");
        dto.setRole(List.of("ROLE_RANDOM"));

        ObjectMapper mapper = new ObjectMapper();

        mockMvc.perform(post("/admin/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_delete_user() throws Exception {
        UserEntity user = userRepository.findByUsername("usuario1").orElseThrow();

        mockMvc.perform(delete("/admin/del/{id}", user.getId()))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.findById(user.getId()).isPresent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_user_notFound() throws Exception {
        mockMvc.perform(delete("/admin/del/{id}", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "usuario1", roles = {"USER", "ADMIN"})
    void user_can_edit_profile() throws Exception {
        UpdateUserDTO dto = new UpdateUserDTO("usuario12");

        ObjectMapper mapper = new ObjectMapper();

        mockMvc.perform(patch("/user/editProfile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_can_search_users() throws Exception{
        mockMvc.perform(get("/admin/search?username=us&page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].username").value("usuario1"));
    }

}
