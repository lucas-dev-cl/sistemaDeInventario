package com.inventario.sistemaDeInventario.Inventory.Model;

import lombok.Getter;

@Getter
public enum MovementType {

    SALE(MovementDirection.OUT), // Venta
    PURCHASE(MovementDirection.IN),       // Compra
    WASTE(MovementDirection.OUT), // Pérdida
    ADJUSTMENT_IN(MovementDirection.IN), // Ajuste de inventario
    ADJUSTMENT_OUT(MovementDirection.OUT);

    private final MovementDirection direction;

    MovementType(MovementDirection direction) {
        this.direction = direction;
    }

}
