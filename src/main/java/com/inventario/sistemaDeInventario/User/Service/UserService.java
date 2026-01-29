package com.inventario.sistemaDeInventario.User.Service;

import com.inventario.sistemaDeInventario.Exception.RoleNotFoundException;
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

        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(roles);

        userRepository.save(user);

        return new MessageResponse("El usuario ha sido creado");
    }

    public Page<UserResponseDTO> getUsers(String username, Pageable pageable){
        // Utilizamos page para obtener los datos, tambien con jpa, para tener paginas
        Page<UserEntity> users = userRepository.findByUsernameStartingWith(username, pageable);

        return userMapper.UserEntityToResponseDtoPage(users);
    }

    public void deleteUser(Long userId){
        // Buscamos al usuario y verificamos que exista
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("usuario", "id", userId));

        userRepository.delete(user);
    }

    public UpdateUserResponse updateMyProfile(UpdateUserDTO dto, UserDetails userDetails){
        UserEntity user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() ->  new UserNotFoundException("usuario", "nombre", userDetails.getUsername()));

        user.setUsername(dto.getUsername());
        userRepository.save(user);

        return new UpdateUserResponse("El nombre de usuario ha sido actualizado", user.getUsername());
    }
}
