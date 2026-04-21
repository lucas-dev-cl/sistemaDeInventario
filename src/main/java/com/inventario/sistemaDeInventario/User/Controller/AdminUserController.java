package com.inventario.sistemaDeInventario.User.Controller;

import com.inventario.sistemaDeInventario.User.DTO.Request.RequestAdminUserDTO;
import com.inventario.sistemaDeInventario.User.DTO.Response.MessageResponse;
import com.inventario.sistemaDeInventario.User.DTO.Response.UserResponseDTO;
import com.inventario.sistemaDeInventario.User.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ROLE_ADMIN')")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin - Usuarios", description = "Operaciones administrativas sobre usuarios")
public class AdminUserController {

    private final UserService service;

    @Operation(
            summary = "Crear usuario",
            description = "Crea un nuevo usuario desde el panel de administración. Requiere rol ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Recurso no encontrado"),
            @ApiResponse(responseCode = "409", description = "El usuario ya existe")
    })
    @PostMapping("/create")
    public ResponseEntity<MessageResponse> createUser(@RequestBody RequestAdminUserDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createUser(dto));    }

    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina un usuario por ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @DeleteMapping("/del/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId){
        service.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar usuario",
            description = "Buscamos un usuario por su username desde un RequestParam"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuarios encontrados"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @GetMapping("/search")
    public ResponseEntity<Page<UserResponseDTO>> searchUser(@RequestParam String username, @ParameterObject Pageable pageable){
        return ResponseEntity.ok(service.getUsers(username, pageable));
    }
}
