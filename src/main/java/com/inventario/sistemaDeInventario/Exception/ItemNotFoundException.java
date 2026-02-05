package com.inventario.sistemaDeInventario.Exception;

public class ItemNotFoundException extends RuntimeException {
    public ItemNotFoundException(Object value) {
        super("El item con el valor " + value + " no ha sido encontrado");
    }
}
