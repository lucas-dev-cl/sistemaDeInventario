package com.inventario.sistemaDeInventario.Exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String name, String field, Object object) {
        super("No ha sido encontrado el " + name + " con el " + field + ": " + object);
    }
}
