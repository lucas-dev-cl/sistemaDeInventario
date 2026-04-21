package com.inventario.sistemaDeInventario.Export.Model;

import org.apache.poi.ss.formula.functions.T;

import java.util.List;

public interface FileExporter<T> {
    byte[] export(List<T> data);
}
