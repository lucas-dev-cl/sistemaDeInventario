package com.inventario.sistemaDeInventario.Plan.DTO.Request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePlanDTO {
    @Schema(
            description = "Nombre del plan",
            example = "Plan Premium"
    )
    @NotBlank(message = "El nombre del plan no puede estar vacío")
    @Size(min = 3, max = 50, message = "El nombre del plan debe tener entre 3 y 50 caracteres")
    private String name;

    @Schema(
            description = "Cantidad máxima de inventarios permitidos por el plan",
            example = "10"
    )
    @Min(value = 1, message = "El plan debe permitir al menos un inventario")
    private int maxInventories;

    @Schema(
            description = "Precio del plan",
            example = "14999.99")
    @NotNull(message = "El precio no puede ser nulo")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal price;
}
