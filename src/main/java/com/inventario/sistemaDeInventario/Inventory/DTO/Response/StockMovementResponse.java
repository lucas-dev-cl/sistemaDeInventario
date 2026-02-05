package com.inventario.sistemaDeInventario.Inventory.DTO.Response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class StockMovementResponse {
    private Long id;
    private Integer quantity;
    private String type;           // "SALE", "PURCHASE", etc.
    private String direction;      // "IN", "OUT"
    private String description;
    private LocalDateTime timestamp;

    // Info del stack relacionado
    private Long stackId;
    private String stackLocation;
    private String itemName;

    // Stock resultante después del movimiento
    private Integer stockAfterMovement;
}
