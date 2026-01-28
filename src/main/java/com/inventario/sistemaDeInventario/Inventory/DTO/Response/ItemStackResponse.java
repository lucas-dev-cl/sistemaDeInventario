package com.inventario.sistemaDeInventario.Inventory.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemStackResponse {
    private Long id;
    private int quantity;
    private ItemResponse item;
}
