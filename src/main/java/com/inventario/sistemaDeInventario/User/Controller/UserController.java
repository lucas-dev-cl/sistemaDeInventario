package com.inventario.sistemaDeInventario.User.Controller;

import com.inventario.sistemaDeInventario.User.DTO.Request.UpdateUserDTO;
import com.inventario.sistemaDeInventario.User.DTO.Response.UpdateUserResponse;
import com.inventario.sistemaDeInventario.User.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@PreAuthorize("hasAnyRole('USER','ADMIN')")
@RequiredArgsConstructor
@RestController
@RequestMapping("/user")
@Tag(name = "USUARIO", description = "Operaciones que puede realizar un usuario autenticado")
public class UserController {

    private final UserService service;

    @Operation(
            summary = "Editar perfil",
            description = "El usuario puede editar su nombre de usuario"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El usuario actualiza su nombre correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "El usuario no ha sido encontrado")
    })
    @PatchMapping("/editProfile")
    public ResponseEntity<UpdateUserResponse> editUserProfile(@RequestBody UpdateUserDTO dto, @AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(service.updateMyProfile(dto, userDetails));
    }
}
