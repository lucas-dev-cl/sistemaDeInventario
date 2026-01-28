package com.inventario.sistemaDeInventario.Inventory.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private String name;
    private int maxSlots;
    private List<InventorySlotResponse> slots;
}
