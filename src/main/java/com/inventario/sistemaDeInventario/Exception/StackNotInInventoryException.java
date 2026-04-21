package com.inventario.sistemaDeInventario.Exception;

public class StackNotInInventoryException extends RuntimeException {
    public StackNotInInventoryException(String message) {
        super(message);
    }
}
