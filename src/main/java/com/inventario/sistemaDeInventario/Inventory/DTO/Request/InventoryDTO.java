package com.inventario.sistemaDeInventario.Inventory.DTO.Request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class InventoryDTO {
    @NotBlank(message = "El nombre del inventario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    @Pattern(
            regexp = "^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ ]",
            message = "El nombre del item no debe contener símbolos"
    )
    private String name;

    @Min(value = 1, message = "El inventario debe tener al menos 1 slot")
    @Max(value = 500, message = "El inventario no puede tener más de 500 slots")
    private int maxSlots;
}
