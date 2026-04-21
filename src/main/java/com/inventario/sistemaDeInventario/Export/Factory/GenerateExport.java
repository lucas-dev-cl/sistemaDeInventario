package com.inventario.sistemaDeInventario.Export.Factory;

import com.inventario.sistemaDeInventario.Export.Model.FileExporter;

import java.util.List;

public abstract class GenerateExport {

    protected abstract FileExporter createExport();

    protected abstract String getType();

    public byte[] export(List<?> data) {
        return createExport().export(data);
    }

}
