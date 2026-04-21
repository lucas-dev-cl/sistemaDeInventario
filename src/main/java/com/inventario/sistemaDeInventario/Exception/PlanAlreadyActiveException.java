package com.inventario.sistemaDeInventario.Exception;

public class PlanAlreadyActiveException extends RuntimeException {
    public PlanAlreadyActiveException(String message) {
        super(message);
    }
}
