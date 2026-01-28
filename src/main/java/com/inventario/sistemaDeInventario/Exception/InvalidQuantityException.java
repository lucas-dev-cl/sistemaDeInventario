package com.inventario.sistemaDeInventario.Exception;

public class InvalidQuantityException extends RuntimeException {
    public InvalidQuantityException(Object quantity) {
        super("La cantidad ingresada no es invalida: " + quantity);
    }
}
