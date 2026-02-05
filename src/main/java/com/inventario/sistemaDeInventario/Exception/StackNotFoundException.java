package com.inventario.sistemaDeInventario.Exception;

public class StackNotFoundException extends RuntimeException {
    public StackNotFoundException(String field, Object value) {
        super("El stack con el " + field + value + " no ha sido encontrado");
    }
}
