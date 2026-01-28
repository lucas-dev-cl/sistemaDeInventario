package com.inventario.sistemaDeInventario.Exception;

public class ItemAlreadyExistsException extends RuntimeException {
    public ItemAlreadyExistsException(String itemName) {
        super("El item " + itemName + " ya existe");
    }
}
