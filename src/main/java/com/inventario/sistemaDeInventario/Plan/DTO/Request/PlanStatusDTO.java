package com.inventario.sistemaDeInventario.Plan.DTO.Request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlanStatusDTO {
    @NotNull(message = "El estado del plan es obligatorio")
    private Boolean active;
}

