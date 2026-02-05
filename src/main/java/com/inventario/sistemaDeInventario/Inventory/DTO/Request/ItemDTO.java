package com.inventario.sistemaDeInventario.Inventory.DTO.Request;

import com.inventario.sistemaDeInventario.Inventory.Model.CategoryEnum;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemDTO {

    @NotBlank(message = "El nombre del item es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Pattern(
            regexp = "^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ ]+$",
            message = "El nombre del item no debe contener símbolos"
    )
    private String name;

    @Size(max = 255, message = "La descripción es demasiado larga")
    private String description;

    @NotNull(message = "La categoría es obligatoria")
    private CategoryEnum category;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @Digits(integer = 10, fraction = 2, message = "Formato de precio inválido")
    private BigDecimal price;

    @NotNull(message = "El stackeable es obligatorio")
    private Boolean stackeable;

    @Min(value = 1, message = "El stack máximo debe ser al menos 1")
    @Max(value = 999, message = "El stack máximo es demasiado grande")
    private Integer maxStackSize;

}
