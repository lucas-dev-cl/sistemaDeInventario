package com.inventario.sistemaDeInventario.Exception;

public class PlanNotFoundException extends RuntimeException {
    public PlanNotFoundException(String planName) {
        super("Plan " + planName + " no encontrado");
    }
}
