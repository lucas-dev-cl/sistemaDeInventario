package com.inventario.sistemaDeInventario.Plan.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlanChangeRequest {
    @NotBlank(message = "El nombre del plan es requerido")
    private String planName;

    // Opcional: si querés que el usuario deje un mensaje
    private String message;
}
