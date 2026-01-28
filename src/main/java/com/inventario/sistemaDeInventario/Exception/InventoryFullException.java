package com.inventario.sistemaDeInventario.Exception;

public class InventoryFullException extends RuntimeException {
    public InventoryFullException(Object value) {
        super("No hay espacio libre en el inventario con el id: " + value);
    }
}
