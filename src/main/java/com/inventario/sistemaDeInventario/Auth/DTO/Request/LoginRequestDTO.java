package com.inventario.sistemaDeInventario.Auth.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoginRequestDTO {
    @NotBlank(message = "Debe ingresar el username")
    private String username;
    @NotBlank(message = "Debe ingresar la contraseña")
    private String password;
}
