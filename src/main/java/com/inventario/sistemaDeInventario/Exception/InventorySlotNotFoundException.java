package com.inventario.sistemaDeInventario.Exception;

public class InventorySlotNotFoundException extends RuntimeException {
    public InventorySlotNotFoundException(Object id) {
        super("El slot con el id" + id + " no ha sido encontrado");
    }
}
