package com.inventario.sistemaDeInventario.Auth.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RegisterRequestDTO {
    @NotBlank(message = "Debe ingresar un nombre de usuario")
    @Size(max = 100, message = "La longitud maxima del nombre de usuario es de 100 caracteres")
    private String username;

    @NotBlank(message = "Debe ingresar una contraseña")
    @Size(min = 6, message = "La longitud minima de la contraseña es de 6 caracteres")
    private String password;
    private String confirmPassword;
}
