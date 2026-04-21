package com.inventario.sistemaDeInventario.Auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventario.sistemaDeInventario.Auth.DTO.Request.LoginRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Request.RegisterRequestDTO;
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
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

import java.util.List;

@SpringBootTest // levanta todo Spring (seguridad, JPA, beans reales)
@ActiveProfiles("test")
@AutoConfigureMockMvc // probás el endpoint real sin levantar Tomcat
@Transactional // rollback automático → tests aislados
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private final ObjectMapper objectMapper = new ObjectMapper(); // Para serializar el DTO a JSON

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService uds;

    @BeforeEach
    void setup(){
        roleRepository.deleteAll();
        userRepository.deleteAll();

        RoleEntity role = new RoleEntity();
        role.setRoleName("ROLE_USER");

        roleRepository.save(role);

        // Crear usuario con contraseña encriptada
        UserEntity user = new UserEntity();
        user.setUsername("usuario1");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setRoles(List.of(role));
        userRepository.save(user);

    }

    @Test
    void registerUserController_happyPath() throws Exception {
        // DTO específico para este test
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario12", "password123", "password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("El usuario usuario12 ha sido registrado"));
    }

    @Test
    void registerUserController_passwordsDoNotMatch() throws Exception {
        // DTO con contraseñas erroneas
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "password123", "pass123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginUser_happyPath() throws Exception {
        // DTO de login
        LoginRequestDTO dto = new LoginRequestDTO("usuario1", "password123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("usuario1"))
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"));
    }

    @Test
    void loginUser_wrongPassword_shouldReturnUnauthorized() throws Exception {
        // DTO con contraseña incorrecta
        LoginRequestDTO dto = new LoginRequestDTO("usuario1", "wrongpass");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginUser_nonExistentUser_shouldReturnNotFound() throws Exception {
        // DTO de login para un usuario que no existe
        LoginRequestDTO dto = new LoginRequestDTO("noexiste", "pass123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }
}
