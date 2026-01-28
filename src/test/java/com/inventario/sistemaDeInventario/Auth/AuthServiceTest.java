package com.inventario.sistemaDeInventario.Auth;

import com.inventario.sistemaDeInventario.Auth.DTO.Request.LoginRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Request.RegisterRequestDTO;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.LoginResponse;
import com.inventario.sistemaDeInventario.Auth.DTO.Response.RegisterResponse;
import com.inventario.sistemaDeInventario.Auth.Service.AuthService;
import com.inventario.sistemaDeInventario.Config.Security.Jwt.JwtService;
import com.inventario.sistemaDeInventario.Config.Security.User.UserDetailsImpl;
import com.inventario.sistemaDeInventario.Exception.PasswordsDoNotMatchException;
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

    // Happy path: El usuario se regitra correctamente
    @Test
    void registerUser(){
        // Arrange, preparamos los dto y when
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "usuario123", "usuario123");
        RoleEntity role = new RoleEntity("ROLE_USER");
        UserEntity user = new UserEntity(dto.getUsername(), dto.getPassword());

        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(false);

        // Cuando roleRepository tenga este parametro, que realice la simulacion
        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.of(role));

        when(passwordEncoder.encode(dto.getPassword()))
                .thenReturn("hashed");

        when(userRepository.save(any(UserEntity.class)))
                .thenReturn(user);

        // Act, ejecutamos la accion que estamos testeando
        RegisterResponse res = service.registerUser(dto);

        // Assert, verificamos el resultado
        assertEquals("El usuario usuario1 ha sido registrado", res.getMessage());

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);

        verify(userRepository).save(captor.capture());

        UserEntity userCaptured = captor.getValue();

        assertEquals("usuario1", userCaptured.getUsername());
        assertEquals("hashed", userCaptured.getPassword());
    }

    // Error path: el nombre de usuario ya existe
    @Test
    void registerUser_UserAlreadyExistsException(){
        // Arrange
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "us123", "us123");

        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(true);

        // Act y Assert
        assertThrows(
                UserAlreadyExistsException.class,
                () -> service.registerUser(dto)
        );

        verify(userRepository, never()).save(any());
    }

    // Error path: las contraseñas del request de register no coinciden
    @Test
    void registerUser_PasswordsDoNotMatchException(){
        // Arrange
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "us12345", "us1234");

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

    // Error path: el role no existe
    @Test
    void registerUser_UserNotFoundException(){
        // Arrage
        RegisterRequestDTO dto = new RegisterRequestDTO("usuario1", "us1234", "us1234");

        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(false);

        // Stubbeamos explicitamente el error que queremos testear
        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () ->  service.registerUser(dto)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void loginUser(){
        // Arrage
        LoginRequestDTO dto = new LoginRequestDTO("usuario1", "usuario123");
        Authentication authentication = mock(Authentication.class); // Mock auxiliar
        UserDetails userDetails = mock(UserDetails.class);

        // al conseguir authorities retorna grantedAuthority, entonces creo la lista y en el stub la retorno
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

        // Act
        LoginResponse res = service.loginUser(dto);

        // Assert
        assertEquals("usuario1", res.getUsername());
        assertEquals("jwt-token", res.getToken());
        assertTrue(res.getRoles().contains("ROLE_USER"));
    }

    @Test
    void getAuthenticatedUserTest_UserNotFoundException(){
        UserDetailsImpl userDetails = mock(UserDetailsImpl.class);

        when(userRepository.findByUsername(userDetails.getUsername()))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> service.getAuthenticatedUser(userDetails)
        );
    }
}
