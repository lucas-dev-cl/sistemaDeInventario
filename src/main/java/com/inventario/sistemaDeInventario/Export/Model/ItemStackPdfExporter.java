package com.inventario.sistemaDeInventario.Export.Model;

import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

public class ItemStackPdfExporter implements FileExporter<ItemStack>{
    @Override
    public byte[] export(List<ItemStack> data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Document doc = new Document();

            // Registramos el documento y preparamos el flujo de salida
            PdfWriter.getInstance(doc, out);

            // Creamos una tabla
            PdfPTable table = new PdfPTable(6);
            addItemStackHeaders(table);
            addRows(table, data);

            doc.add(table); // Agregamos la tabla al documento

            // Generamos el PDF
            return out.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Método para añadirle las columnas al pdf
     *
     * @param table
     */
    private void addItemStackHeaders(PdfPTable table){
        // Valores de las columnas
        Stream.of("Item_Id", "Nombre", "Cantidad", "Ubicacion", "Costo Unitario", "Total")
                .forEach(s -> table.addCell(createHeaderCell(s))); // Añadimos las celdas
    }

    /**
     * Agregamos los valores de las filas, dependiendo de los valores de la lista
     *
     * @param table
     * @param data
     */
    private void addRows(PdfPTable table, List<ItemStack> data){
        data.forEach(object -> {
            table.addCell(String.valueOf(object.getItem().getId())); // ID del item
            table.addCell(object.getItem().getName()); // Nombre del item
            table.addCell(String.valueOf(object.getQuantity())); //  Cantidad del item
            table.addCell(object.getSlot().getInventory().getName()); // Inventario al que pertenece
            table.addCell(String.valueOf(object.getItem().getPrice())); // Obtenemos el precio unitario
            table.addCell(String.valueOf(object.getItem().getPrice().multiply(new BigDecimal(object.getQuantity())))); // Precio total
            // Al terminar con un objeto, seguimos con un salto de linea
        });
    }

    /**
     * Creamos los headers dependiendo de los textos que ingresemos
     *
     * @param text, texto que queremos que lleve la celda
     * @return retorna la celda creada
     */
    private PdfPCell createHeaderCell(String text){
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setBackgroundColor(Color.GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorderWidth(2);
        cell.setPadding(5);

        return cell;
    }
}
