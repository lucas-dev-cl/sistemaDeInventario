package com.inventario.sistemaDeInventario.Export.Generators;

import com.inventario.sistemaDeInventario.Export.Factory.GenerateExport;
import com.inventario.sistemaDeInventario.Export.Model.ItemStackExcelExporter;
import com.inventario.sistemaDeInventario.Export.Model.FileExporter;
import org.springframework.stereotype.Component;

@Component
public class GenerateItemStackExcel extends GenerateExport {
    @Override
    public FileExporter createExport() {
        return new ItemStackExcelExporter();
    }

    @Override
    protected String getType() {
        return "excel";
    }
}
