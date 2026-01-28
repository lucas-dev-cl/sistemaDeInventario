package com.inventario.sistemaDeInventario.Exception;

public class SlotAlreadyEmptyException extends RuntimeException {
    public SlotAlreadyEmptyException(Object id) {
        super("El slot con el id " + id + " ya es está vacío");
    }
}
