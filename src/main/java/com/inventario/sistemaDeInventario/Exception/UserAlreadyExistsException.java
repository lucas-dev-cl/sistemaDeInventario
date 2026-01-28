package com.inventario.sistemaDeInventario.Exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String username) {
        super("El usuario con el nombre: " + username + " ya existe");
    }
}
