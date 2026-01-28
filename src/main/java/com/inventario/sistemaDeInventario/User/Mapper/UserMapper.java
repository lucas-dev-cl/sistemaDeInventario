package com.inventario.sistemaDeInventario.User.Mapper;

import com.inventario.sistemaDeInventario.User.DTO.Response.UserResponseDTO;
import com.inventario.sistemaDeInventario.User.Model.RoleEntity;
import com.inventario.sistemaDeInventario.User.Model.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

    public Page<UserResponseDTO> UserEntityToResponseDtoPage(Page<UserEntity> users){
        // Pasamos por cada usuario y dentro pasamos por cada role y obtenemos el nombre de los roles
        List<String> roles = users
                .stream()
                .map(user -> user.getRoles()
                        .stream()
                        .map(RoleEntity::getRoleName)
                        .toList().toString())
                .toList();

        // Usamos map directamente porque viene de la implementacion de Page que ya usa un stream dentro
        return users.map(user -> new UserResponseDTO(user.getUsername(), roles, user.isEnabled()));
    }


}
