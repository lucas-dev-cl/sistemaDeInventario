package com.inventario.sistemaDeInventario.Auth;

import com.inventario.sistemaDeInventario.Auth.DTO.Request.LoginRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Request.RegisterRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.LoginResponse;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.RegisterResponse;
import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Config.Security.Jwt.JwtService;
import com.inventario.sistemaDeInventario.Config.Security.User.UserDetailsImpl;
import com.inventario.sistemaDeInventario.Exception.PasswordsDoNotMatchException;
import com.inventario.sistemaDeInventario.Exception.RoleNotFoundException;
import com.inventario.sistemaDeInventario.Exception.UserAlreadyExistsException;
import com.inventario.sistemaDeInventario.Exception.UserNotFoundException;
import com.inventario.sistemaDeInventario.User.Model.RoleEntity;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.RoleRepository;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService")
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService service;

    /* ============================
       REGISTRO DE USUARIO
       ============================ */
    @Nested
    @DisplayName("Registro de usuarios")
    class RegisterUser {

        private RegisterRequestDTO dto;
        private RoleEntity role;

        @BeforeEach
        void setUp() {
            dto = new RegisterRequestDTO("usuario1", "usuario123", "usuario123");
            role = new RoleEntity("ROLE_USER");
        }

        @Test
        @DisplayName("Registra correctamente al usuario cuando los datos son válidos")
        void shouldRegisterUserSuccessfully() {
            UserEntity user = new UserEntity(dto.getUsername(), "hashed");

            when(userRepository.existsByUsername(dto.getUsername()))
                    .thenReturn(false);

            when(roleRepository.findByRoleName("ROLE_USER"))
                    .thenReturn(Optional.of(role));

            when(userRepository.save(any(UserEntity.class)))
                    .thenReturn(user);

            when(passwordEncoder.encode(dto.getPassword()))
                    .thenReturn("hashed");

            RegisterResponse res = service.registerUser(dto);

            assertEquals("El usuario usuario1 ha sido registrado", res.getMessage());

            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());

            UserEntity saved = captor.getValue();
            assertEquals("usuario1", saved.getUsername());
            assertEquals("hashed", saved.getPassword());
        }

        @Test
        @DisplayName("Lanza excepción si el username ya existe")
        void shouldThrowExceptionWhenUsernameAlreadyExists() {
            when(userRepository.existsByUsername(dto.getUsername()))
                    .thenReturn(true);

            assertThrows(
                    UserAlreadyExistsException.class,
                    () -> service.registerUser(dto)
            );

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Lanza excepción si las contraseñas no coinciden")
        void shouldThrowExceptionWhenPasswordsDoNotMatch() {
            RegisterRequestDTO invalidDto =
                    new RegisterRequestDTO("usuario1", "pass1", "pass2");

            assertThrows(
                    PasswordsDoNotMatchException.class,
                    () -> service.registerUser(invalidDto)
            );

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Lanza excepción si el rol ROLE_USER no existe")
        void shouldThrowExceptionWhenRoleNotFound() {
            when(roleRepository.findByRoleName("ROLE_USER"))
                    .thenReturn(Optional.empty());

            assertThrows(
                    RoleNotFoundException.class,
                    () -> service.registerUser(dto)
            );

            verify(userRepository, never()).save(any());
        }
    }

    /* ============================
       LOGIN
       ============================ */
    @Nested
    @DisplayName("Login de usuario")
    class LoginUser {

        @Test
        @DisplayName("Autentica correctamente y retorna JWT y roles")
        void shouldLoginUserSuccessfully() {
            LoginRequestDTO dto = new LoginRequestDTO("usuario1", "usuario123");

            Authentication authentication = mock(Authentication.class);
            UserDetails userDetails = mock(UserDetails.class);

            Collection<? extends GrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority("ROLE_USER"));

            when(authenticationManager.authenticate(any()))
                    .thenReturn(authentication);

            when(authentication.getPrincipal())
                    .thenReturn(userDetails);

            when(jwtService.generateToken(userDetails))
                    .thenReturn("jwt-token");

            when(userDetails.getUsername())
                    .thenReturn("usuario1");

            doReturn(authorities)
                    .when(userDetails)
                    .getAuthorities();

            LoginResponse res = service.loginUser(dto);

            assertEquals("usuario1", res.getUsername());
            assertEquals("jwt-token", res.getToken());
            assertTrue(res.getRoles().contains("ROLE_USER"));
        }
    }

    /* ============================
       USUARIO AUTENTICADO
       ============================ */
    @Nested
    @DisplayName("Usuario autenticado")
    class GetAuthenticatedUser {

        @Test
        @DisplayName("Lanza excepción si el usuario no existe en la base de datos")
        void shouldThrowExceptionWhenUserNotFound() {
            UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

            when(userRepository.findByUsername(userDetails.getUsername()))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserNotFoundException.class,
                    () -> service.getAuthenticatedUser(userDetails)
            );
        }
    }
}

