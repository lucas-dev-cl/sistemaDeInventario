package com.inventario.sistemaDeInventario.User;

import com.inventario.sistemaDeInventario.Exception.RoleNotFoundException;
import com.inventario.sistemaDeInventario.Exception.UserAlreadyExistsException;
import com.inventario.sistemaDeInventario.Exception.UserNotFoundException;
import com.inventario.sistemaDeInventario.Plan.Model.PlanEntity;
import com.inventario.sistemaDeInventario.Plan.Repository.PlanRepository;
import com.inventario.sistemaDeInventario.User.DTO.Request.RequestAdminUserDTO;
import com.inventario.sistemaDeInventario.User.DTO.Request.UpdateUserDTO;
import com.inventario.sistemaDeInventario.User.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.User.DTO.Response.UpdateUserResponse;
import com.inventario.sistemaDeInventario.User.DTO.Response.UserResponseDTO;
import com.inventario.sistemaDeInventario.User.Mapper.UserMapper;
import com.inventario.sistemaDeInventario.User.Model.RoleEntity;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import com.inventario.sistemaDeInventario.User.Repository.RoleRepository;
import com.inventario.sistemaDeInventario.User.Repository.UserRepository;
import com.inventario.sistemaDeInventario.User.Service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private PlanRepository planRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService service;

    private UserEntity user;

    @BeforeEach
    void setUpGlobal(){
        user = new UserEntity();
        user.setUsername("usuario1");
    }

    @Nested
    @DisplayName("createUser()")
    class CreateUserTests {

        private RequestAdminUserDTO dto;

        @BeforeEach
        void setUp(){
            dto = new RequestAdminUserDTO();
            dto.setUsername("usuario1");
            dto.setPassword("1234usuario");
            dto.setRole(List.of("ROLE_USER"));
        }

        @Test
        @DisplayName("Debe crear un usuario correctamente cuando los datos son válidos")
        void shouldCreateUserSuccessfully() {
            // Arrange

            RoleEntity role = new RoleEntity();
            role.setRoleName("ROLE_USER");
            dto.setRole(List.of(role.getRoleName()));

            PlanEntity plan = new PlanEntity();
            plan.setName("BASIC");

            when(userRepository.existsByUsername(dto.getUsername()))
                    .thenReturn(false);

            when(roleRepository.findByRoleName("ROLE_USER"))
                    .thenReturn(Optional.of(role));

            when(planRepository.findByName(plan.getName()))
                    .thenReturn(Optional.of(plan));

            when(passwordEncoder.encode(dto.getPassword()))
                    .thenReturn("hashed");

            // Act
            MessageResponse msgRes = service.createUser(dto);

            // Assert
            assertEquals("El usuario ha sido creado", msgRes.getMessage());

            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());

            UserEntity userCaptured = captor.getValue();

            assertEquals("usuario1", userCaptured.getUsername());
            assertEquals("hashed", userCaptured.getPassword());
        }

        @Test
        @DisplayName("Debe lanzar UserAlreadyExistsException si el username ya existe")
        void shouldThrowUserAlreadyExistsException() {
            // Arrange

            when(userRepository.existsByUsername(dto.getUsername()))
                    .thenReturn(true);

            // Act + Assert
            assertThrows(
                    UserAlreadyExistsException.class,
                    () -> service.createUser(dto)
            );

            verify(userRepository, never()).save(any(UserEntity.class));
        }

        @Test
        @DisplayName("Debe lanzar RoleNotFoundException si el rol no existe")
        void shouldThrowRoleNotFoundException() {
            // Arrange

            when(userRepository.existsByUsername(dto.getUsername()))
                    .thenReturn(false);

            when(roleRepository.findByRoleName("ROLE_USER"))
                    .thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(
                    RoleNotFoundException.class,
                    () -> service.createUser(dto)
            );

            verify(userRepository, never()).save(any(UserEntity.class));
        }
    }

    @Nested
    @DisplayName("deleteUser()")
    class DeleteUserTests {

        @Test
        @DisplayName("Debe eliminar el usuario cuando existe")
        void shouldDeleteUserSuccessfully() {
            // Arrange
            when(userRepository.findById(2L))
                    .thenReturn(Optional.of(user));

            // Act
            service.deleteUser(2L);

            // Assert
            verify(userRepository).delete(user);
        }

        @Test
        @DisplayName("Debe lanzar UserNotFoundException cuando el usuario no existe")
        void shouldThrowUserNotFoundException() {
            // Arrange
            when(userRepository.findById(2L))
                    .thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(
                    UserNotFoundException.class,
                    () -> service.deleteUser(2L)
            );

            verify(userRepository, never()).delete(any(UserEntity.class));
        }
    }

    /**
     * Happy Path: obtención de usuarios con paginación y filtro por username.
     *
     * El test valida que:
     * - Se consulten los usuarios cuyo username comience con el valor indicado.
     * - El repositorio retorne una página válida de usuarios.
     * - Los usuarios se mapeen correctamente a UserResponseDTO.
     * - La paginación y el contenido sean correctos.
     */
    @Test
    void getUsersTest(){
        // Arrange

        // Paginación solicitada
        Pageable pageable = PageRequest.of(0, 10);

        // Página simulada que devuelve el repositorio
        Page<UserEntity> userPage = new PageImpl<>(List.of(user), pageable, 1);

        // DTO esperado luego del mapeo
        UserResponseDTO userResponseDto = new UserResponseDTO();
        userResponseDto.setUsername("usuario1");

        // Página de DTOs que devuelve el mapper
        Page<UserResponseDTO> dtoPage = new PageImpl<>(List.of(userResponseDto), pageable, 1);

        // Simulamos la búsqueda por username
        when(userRepository.findByUsernameStartingWith("usu", pageable))
                .thenReturn(userPage);

        // Simulamos el mapeo de entidades a DTOs
        when(userMapper.UserEntityToResponseDtoPage(userPage))
                .thenReturn(dtoPage);

        // Act

        // Ejecutamos la obtención de usuarios
        Page<UserResponseDTO> userPageRes = service.getUsers("usu", pageable);

        // Assert

        // Validamos la respuesta
        assertNotNull(userPageRes);
        assertEquals(1, userPageRes.getTotalElements());
        assertEquals("usuario1", userPageRes.getContent().get(0).getUsername());

        // Verificamos que se haya llamado al repositorio correctamente
        verify(userRepository).findByUsernameStartingWith("usu", pageable);
    }

    @Nested
    @DisplayName("updateMyProfile()")
    class UpdateMyProfileTests {

        private UpdateUserDTO dto;
        private UserDetails userDetails;

        @BeforeEach
        void setUp(){
            // DTO con los datos para actualizar
            dto = new UpdateUserDTO();
            dto.setUsername("usuario1");

            // Usuario autenticado
            userDetails = mock(UserDetails.class);
        }

        @Test
        @DisplayName("Debe actualizar el perfil del usuario autenticado")
        void shouldUpdateMyProfileSuccessfully() {
            // Arrange
            user.setUsername(dto.getUsername());

            // Simulamos el username del usuario autenticado
            when(userDetails.getUsername())
                    .thenReturn("usuario1");

            // Simulamos la búsqueda exitosa del usuario
            when(userRepository.findByUsername("usuario1"))
                    .thenReturn(Optional.of(user));

            // Act

            // Ejecutamos la actualización del perfil
            UpdateUserResponse res = service.updateMyProfile(dto, userDetails);

            // Assert

            // Validamos la respuesta
            assertEquals("El nombre de usuario ha sido actualizado", res.getMessage());
            assertEquals("usuario1", res.getUsername());

            // Capturamos el usuario guardado
            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());

            UserEntity userCaptured = captor.getValue();

            // Validamos los datos persistidos
            assertEquals("usuario1", userCaptured.getUsername());
        }

        @Test
        @DisplayName("Debe lanzar UserNotFoundException si el usuario no existe")
        void shouldThrowUserNotFoundException() {
            // Arrange

            // Simulamos el username del usuario autenticado
            when(userDetails.getUsername())
                    .thenReturn("usuario1");

            // Simulamos que el usuario no existe
            when(userRepository.findByUsername("usuario1"))
                    .thenReturn(Optional.empty());

            // Act + Assert

            // Se espera la excepción correspondiente
            assertThrows(
                    UserNotFoundException.class,
                    () -> service.updateMyProfile(dto, userDetails)
            );

            // Verificamos que nunca se haya intentado guardar el usuario
            verify(userRepository, never()).save(any(UserEntity.class));
        }
    }

}
