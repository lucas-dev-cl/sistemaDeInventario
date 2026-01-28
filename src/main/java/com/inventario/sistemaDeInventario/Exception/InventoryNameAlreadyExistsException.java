package com.inventario.sistemaDeInventario.Exception;

public class InventoryNameAlreadyExistsException extends RuntimeException {
    public InventoryNameAlreadyExistsException(String inventoryName) {
        super("El inventario con el nombre " + inventoryName + " ya existe");
    }
}
