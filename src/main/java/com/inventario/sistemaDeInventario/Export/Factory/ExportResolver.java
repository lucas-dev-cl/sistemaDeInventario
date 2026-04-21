package com.inventario.sistemaDeInventario.Export.Factory;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ExportResolver {

    // Creamos atributo
    private final Map<String, GenerateExport> exports;

    public ExportResolver(List<GenerateExport> exportList){
        // Le damos el valor
        // El string es el tipo de dato y el segundo parametro seria la implementacion que elegimos
        this.exports = exportList.stream()
                .collect(Collectors.toMap(type -> type.getType(), e -> e));
    }

    // Extraemos la extraccion por su tipo
    public GenerateExport getExport(String type){
        return exports.get(type);
    }
}
