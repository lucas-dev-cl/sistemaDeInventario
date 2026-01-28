package com.inventario.sistemaDeInventario.User;

import com.inventario.sistemaDeInventario.Exception.UserAlreadyExistsException;
import com.inventario.sistemaDeInventario.Exception.UserNotFoundException;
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
    private UserMapper userMapper;

    @InjectMocks
    private UserService service;

    /**
     * Happy Path: creación correcta de un usuario administrador.
     *
     * El test valida que:
     * - El username no exista previamente.
     * - El rol solicitado exista en la base de datos.
     * - La contraseña se encodee correctamente.
     * - El usuario se persista con los datos esperados.
     * - Se retorne el mensaje de confirmación adecuado.
     */
    @Test
    void createUserTest(){
        // Arrage

        // DTO de entrada con los datos del nuevo usuario
        RequestAdminUserDTO dto = new RequestAdminUserDTO();
        dto.setUsername("usuario1");
        dto.setPassword("1234usuario");

        // Rol existente en el sistema
        RoleEntity role = new RoleEntity();
        role.setRoleName("ROLE_USER");
        dto.setRole(List.of(role.getRoleName()));

        // Simulamos que el username no existe
        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(false);

        // Simulamos la búsqueda del rol solicitado
        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.of(role));

        // Simulamos el encodeo de la contraseña
        when(passwordEncoder.encode(dto.getPassword()))
                .thenReturn("hashed");

        // Act

        // Ejecutamos la creación del usuario
        MessageResponse msgRes = service.createUser(dto);

        // Assert

        // Validamos el mensaje de respuesta
        assertEquals("El usuario ha sido creado", msgRes.getMessage());

        // Capturamos el usuario guardado en el repositorio
        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);

        verify(userRepository).save(captor.capture());

        UserEntity userCaptured = captor.getValue();

        // Validamos los datos persistidos
        assertEquals("usuario1", userCaptured.getUsername());
        assertEquals("hashed", userCaptured.getPassword());
    }

    /**
     * Error Path: el nombre de usuario ya existe.
     *
     * El test valida que:
     * - Se detecte que el username ya está registrado.
     * - Se lance la excepción UserAlreadyExistsException.
     * - No se intente persistir el usuario en el repositorio.
     */
    @Test
    void createUser_UserAlreadyExistsException(){
        // Arrage

        // DTO con datos del usuario a crear
        RequestAdminUserDTO dto = new RequestAdminUserDTO();
        dto.setUsername("usuario1");
        dto.setPassword("1234usuario");

        // Simulamos que el username ya existe en la base de datos
        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(true);

        // Act + assert

        // Se espera que se lance la excepción correspondiente
        assertThrows(
                UserAlreadyExistsException.class,
                () -> service.createUser(dto)
        );

        // Verificamos que nunca se haya intentado guardar el usuario
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    /**
     * Error Path: el rol de usuario no existe en la base de datos.
     *
     * El test valida que:
     * - El username no exista previamente.
     * - El rol solicitado no sea encontrado.
     * - Se lance la excepción UserNotFoundException.
     * - No se persista ningún usuario.
     */
    @Test
    void createUser_UserNotFoundException(){
        // Arrage

        // DTO con rol inexistente
        RequestAdminUserDTO dto = new RequestAdminUserDTO();
        dto.setUsername("usuario1");
        dto.setPassword("1234usuario");
        dto.setRole(List.of("ROLE_USER"));

        // Simulamos que el username no existe
        when(userRepository.existsByUsername(dto.getUsername()))
                .thenReturn(false);

        // Simulamos que el rol no está en la base de datos
        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.empty());

        // Act + assert

        // Se espera la excepción cuando el rol no es encontrado
        assertThrows(
                UserNotFoundException.class,
                () -> service.createUser(dto)
        );

        // Verificamos que no se haya intentado guardar el usuario
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    /**
     * Happy Path: eliminación correcta de un usuario.
     *
     * El test valida que:
     * - El usuario exista en la base de datos.
     * - Se invoque correctamente el método delete del repositorio.
     */
    @Test
    void deleteUserTest(){
        // Arrage

        // ID del usuario a eliminar
        Long userId = 2L;

        // Usuario existente en la base de datos
        UserEntity user = new UserEntity();
        user.setUsername("usuario1");

        // Simulamos la búsqueda exitosa del usuario
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        // Act

        // Ejecutamos la eliminación del usuario
        service.deleteUser(userId);

        // Verificamos que el usuario haya sido eliminado
        verify(userRepository).delete(user);
    }

    /**
     * Error Path: el usuario no ha sido encontrado para eliminar.
     *
     * El test valida que:
     * - No se encuentre el usuario por su ID.
     * - Se lance la excepción UserNotFoundException.
     * - No se intente eliminar ningún usuario.
     */
    @Test
    void deleteUser_UserNotFoundException(){
        // Arrange

        // ID de usuario inexistente
        Long userId = 2L;

        // Simulamos que el usuario no existe
        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        // Act + Assert

        // Se espera la excepción al intentar eliminar un usuario inexistente
        assertThrows(
                UserNotFoundException.class,
                () -> service.deleteUser(userId)
        );

        // Verificamos que nunca se haya llamado al delete
        verify(userRepository, never()).delete(any(UserEntity.class));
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

        // Usuario de prueba
        UserEntity user = new UserEntity();
        user.setUsername("usuario1");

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

    /**
     * Happy Path: actualización del perfil del usuario autenticado.
     *
     * El test valida que:
     * - Se obtenga el username desde UserDetails.
     * - El usuario exista en la base de datos.
     * - Se actualicen los datos correctamente.
     * - Se persista el usuario modificado.
     * - Se retorne el mensaje de confirmación esperado.
     */
    @Test
    void updateMyProfile(){
        // Arrange

        // DTO con los datos a actualizar
        UpdateUserDTO dto = new UpdateUserDTO();
        dto.setUsername("usuario1");

        // Usuario autenticado
        UserDetails userDetails = mock(UserDetails.class);

        UserEntity user = new UserEntity();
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

    /**
     * Error Path: el usuario autenticado no existe en la base de datos.
     *
     * El test valida que:
     * - No se encuentre el usuario por su username.
     * - Se lance la excepción UserNotFoundException.
     * - No se persista ningún cambio.
     */
    @Test
    void updateMyProfile_UserNotFoundException(){
        // Arrange

        UpdateUserDTO dto = new UpdateUserDTO();
        UserDetails userDetails = mock(UserDetails.class);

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
