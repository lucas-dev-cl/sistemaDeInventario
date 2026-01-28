package com.inventario.sistemaDeInventario.Inventory.DTO.Request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemStackDTO {
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private int quantity;

    @NotBlank(message = "El nombre del item es obligatorio")
    private String itemName;

    @NotBlank(message = "El nombre del inventario es obligatorio")
    private String inventoryName;
}
