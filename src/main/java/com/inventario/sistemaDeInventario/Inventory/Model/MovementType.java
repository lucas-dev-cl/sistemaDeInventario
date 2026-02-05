package com.inventario.sistemaDeInventario.Inventory.Model;

public enum MovementType {
    SALE,           // Venta
    PURCHASE,       // Compra
    ADJUSTMENT,     // Ajuste de inventario
    WASTE,          // Merma/pérdida
    INTERNAL_USE,   // Uso interno
    RETURN          // Devolución
}
