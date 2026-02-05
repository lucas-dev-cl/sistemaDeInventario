package com.inventario.sistemaDeInventario.Exception;

public class InventoryLimitExceededException extends RuntimeException {
    public InventoryLimitExceededException(String message) {
        super(message);
    }
}
