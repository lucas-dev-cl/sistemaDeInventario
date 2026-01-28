package com.inventario.sistemaDeInventario.User.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RequestAdminUserDTO {
    @NotBlank(message = "Debe ingresar un username")
    private String username;
    @NotBlank(message = "Debe ingresar una contraseña")
    private String password;
    private List<String> role;
}
