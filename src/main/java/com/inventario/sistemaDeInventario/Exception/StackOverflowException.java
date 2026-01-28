package com.inventario.sistemaDeInventario.Exception;

public class StackOverflowException extends RuntimeException {
    public StackOverflowException(Object value) {
        super("El maximo stack es de: " + value);
    }
}
