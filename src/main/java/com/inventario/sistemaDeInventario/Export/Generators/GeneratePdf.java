package com.inventario.sistemaDeInventario.Export.Generators;

import com.inventario.sistemaDeInventario.Export.Factory.GenerateExport;
import com.inventario.sistemaDeInventario.Export.Model.FileExporter;
import com.inventario.sistemaDeInventario.Export.Model.ItemStackPdfExporter;
import org.springframework.stereotype.Component;

@Component
public class GeneratePdf extends GenerateExport {

    @Override
    public FileExporter createExport() {
        return new ItemStackPdfExporter();
    }

    @Override
    protected String getType() {
        return "pdf";
    }

}
