package com.inventario.sistemaDeInventario.Exception;

public class InventoryNotFoundException extends RuntimeException {
    public InventoryNotFoundException(Object value) {
        super("El inventario con el valor " + value + " no ha sido encontrado");
    }
}
