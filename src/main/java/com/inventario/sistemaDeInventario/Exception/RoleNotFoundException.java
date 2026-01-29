package com.inventario.sistemaDeInventario.Exception;

public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException(String roleName) {
        super("El rol " + roleName + " no existe");
    }
}
