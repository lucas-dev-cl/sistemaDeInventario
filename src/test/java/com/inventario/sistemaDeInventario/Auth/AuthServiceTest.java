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
public class AuthServiceTest {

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

    // Happy path: El usuario se registra correctamente cuando el username no existe,
    // las contraseñas coinciden y el rol ROLE_USER existe.
    @Test
    void registerUser(){
        // Arrange, preparamos los dto y when
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "usuario123", "usuario123");
        RoleEntity role = new RoleEntity("ROLE_USER");
        UserEntity user = new UserEntity(dto.getUsername(), dto.getPassword());

        // Stub para simular que el username no existe aún
        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(false);

        // Stub para simular que el rol ROLE_USER existe
        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.of(role));

        // Stub para simular que la contraseña se hashea
        when(passwordEncoder.encode(dto.getPassword()))
                .thenReturn("hashed");

        // Stub para simular el guardado del usuario en el repositorio
        when(userRepository.save(any(UserEntity.class)))
                .thenReturn(user);

        // Act, ejecutamos la accion que estamos testeando
        RegisterResponse res = service.registerUser(dto);

        // Assert, verificamos el resultado
        assertEquals("El usuario usuario1 ha sido registrado", res.getMessage());

        // Capturamos el usuario que se guardó para verificar los datos
        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);

        verify(userRepository).save(captor.capture());

        UserEntity userCaptured = captor.getValue();

        // Verificamos que los valores guardados sean correctos
        assertEquals("usuario1", userCaptured.getUsername());
        assertEquals("hashed", userCaptured.getPassword());
    }

    // Error path: Lanza UserAlreadyExistsException si el username ya existe
    @Test
    void registerUser_UserAlreadyExistsException(){
        // Arrange

        // DTO de registro
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "us123", "us123");

        // Stub para simular que el username ya existe
        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(true);

        // Act y Assert
        assertThrows(
                UserAlreadyExistsException.class,
                () -> service.registerUser(dto)
        );

        verify(userRepository, never()).save(any());
    }

    // Error path: Lanza PasswordsDoNotMatchException si las contraseñas no coinciden
    @Test
    void registerUser_PasswordsDoNotMatchException(){
        // Arrange

        // DTO con contraseñas diferentes
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "us12345", "us1234");

        // Stub para simular que el username no existe
        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(false);

        // La lógica interna del método SIEMPRE se ejecuta
        // Act y Assert
        assertThrows(
                PasswordsDoNotMatchException.class,
                () -> service.registerUser(dto)
        );

        verify(userRepository, never()).save(any());
    }

    // Error path: Lanza RoleNotFoundException si el rol ROLE_USER no existe en la DB
    @Test
    void registerUser_UserNotFoundException(){
        // Arrage
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "us1234", "us1234");

        // Stub para simular que el username no existe
        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(false);

        // Stubbeamos explicitamente el error que queremos testear
        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.empty());

        // Act + Assert: Se espera la excepción y no se debe llamar a save
        assertThrows(
                RoleNotFoundException.class,
                () ->  service.registerUser(dto)
        );

        verify(userRepository, never()).save(any());
    }

    // Happy path: El usuario se autentica correctamente y recibe un JWT y roles
    @Test
    void loginUser(){
        // Arrage

        // DTO de login y mocks necesarios
        LoginRequestDTO dto = new LoginRequestDTO("usuario1", "usuario123");
        Authentication authentication = mock(Authentication.class); // Mock auxiliar
        UserDetails userDetails = mock(UserDetails.class);

        // al conseguir authorities retorna grantedAuthority, entonces creo la lista y en el stub la retorno
        // Se simula la autoridad ROLE_USER
        Collection<? extends GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_USER"));

        // Stubs para simular la autenticación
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

        // Act: Ejecutamos el método login
        LoginResponse res = service.loginUser(dto);

        // Assert: Verificamos que el token, username y roles sean correctos
        assertEquals("usuario1", res.getUsername());
        assertEquals("jwt-token", res.getToken());
        assertTrue(res.getRoles().contains("ROLE_USER"));
    }

    // Error path: Lanza UserNotFoundException si el usuario autenticado no existe en la DB
    @Test
    void getAuthenticatedUserTest_UserNotFoundException(){
        // Arrage

        // Mockeamos UserDetailsImpl
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        // Stub para simular que no existe en el repositorio
        when(userRepository.findByUsername(userDetails.getUsername()))
                .thenReturn(Optional.empty());

        // Act + Assert: Se espera la excepción
        assertThrows(
                UserNotFoundException.class,
                () -> service.getAuthenticatedUser(userDetails)
        );
    }
}
