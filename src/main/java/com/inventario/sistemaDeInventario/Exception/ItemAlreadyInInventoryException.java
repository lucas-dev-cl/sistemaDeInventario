package com.inventario.sistemaDeInventario.Exception;

public class ItemAlreadyInInventoryException extends RuntimeException {
    public ItemAlreadyInInventoryException(String message) {
        super("El item ya existe en el inventario");
    }
}
