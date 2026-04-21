package com.inventario.sistemaDeInventario.User.Service;

import com.inventario.sistemaDeInventario.Exception.PlanNotFoundException;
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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final PlanRepository planRepository;

    /**
     * Crea un nuevo usuario en el sistema con el plan BASIC por defecto.
     *
     * <p>Verifica que el nombre de usuario no exista previamente.
     * Asigna el plan BASIC y los roles especificados en el DTO.
     * La contraseña es almacenada de forma segura utilizando un encoder.</p>
     *
     * @param dto Datos necesarios para la creación del usuario administrador.
     * @return Mensaje indicando que el usuario fue creado correctamente.
     *
     * @throws UserAlreadyExistsException si el nombre de usuario ya existe.
     * @throws RoleNotFoundException si alguno de los roles especificados no existe.
     * @throws IllegalStateException si el plan BASIC no se encuentra en el sistema.
     */
    @Transactional
    public MessageResponse createUser(RequestAdminUserDTO dto){
        // Verificamos si el nombre de usuario ya existe
        if(userRepository.existsByUsername(dto.getUsername())){
            throw new UserAlreadyExistsException(dto.getUsername());
        }

        // Obtenemos la lista de roles (String) y los pasamos a RoleEntity
        List<RoleEntity> roles = dto.getRole().stream()
                .map(s -> roleRepository.findByRoleName(s)
                        .orElseThrow(() -> new RoleNotFoundException(s)))
                .toList();

        // Buscamos plan por nombre
        PlanEntity plan = planRepository.findByName("BASIC").orElseThrow(() -> new PlanNotFoundException("BASIC"));

        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(roles);
        user.setPlan(plan);

        userRepository.save(user);

        return new MessageResponse("El usuario ha sido creado");
    }

    /**
     * Obtiene una página de usuarios filtrados por nombre de usuario.
     *
     * <p>La búsqueda permite coincidencias parciales utilizando
     * {@code startsWith} sobre el nombre de usuario.
     * Los resultados se devuelven de forma paginada.</p>
     *
     * @param username Texto por el cual comienza el nombre de usuario.
     * @param pageable Información de paginación.
     * @return Página de usuarios mapeados a {@link UserResponseDTO}.
     */
    public Page<UserResponseDTO> getUsers(String username, Pageable pageable){
        // Utilizamos page para obtener los datos, tambien con jpa, para tener paginas
        Page<UserEntity> users = userRepository.findByUsernameStartingWith(username, pageable);

        return userMapper.UserEntityToResponseDtoPage(users);
    }

    /**
     * Elimina un usuario del sistema a partir de su identificador.
     *
     * <p>Verifica que el usuario exista antes de proceder con su eliminación.
     * En caso contrario, se lanza una excepción {@link UserNotFoundException}.</p>
     *
     * @param userId Identificador del usuario a eliminar.
     * @throws UserNotFoundException si el usuario no existe.
     */
    @Transactional
    public void deleteUser(Long userId){
        // Buscamos al usuario y verificamos que exista
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("usuario", "id", userId));

        userRepository.delete(user);
    }

    /**
     * Actualiza el perfil del usuario autenticado.
     *
     * <p>Permite modificar los datos básicos del perfil del usuario
     * actualmente autenticado. En caso de que el usuario no exista,
     * se lanza una excepción {@link UserNotFoundException}.</p>
     *
     * @param dto         Datos actualizados del usuario.
     * @param userDetails Usuario autenticado.
     * @return Respuesta con un mensaje de confirmación y el nuevo nombre de usuario.
     *
     * @throws UserNotFoundException si el usuario autenticado no existe.
     */
    @Transactional
    public UpdateUserResponse updateMyProfile(UpdateUserDTO dto, UserDetails userDetails){
        UserEntity user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() ->  new UserNotFoundException("usuario", "nombre", userDetails.getUsername()));

        user.setUsername(dto.getUsername());
        userRepository.save(user);

        return new UpdateUserResponse("El nombre de usuario ha sido actualizado", user.getUsername());
    }
}
