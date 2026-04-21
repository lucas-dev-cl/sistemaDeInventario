package com.inventario.sistemaDeInventario.Export.Model;

import com.inventario.sistemaDeInventario.Inventory.Model.ItemStack;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class ItemStackExcelExporter implements FileExporter<ItemStack>{
    @Override
    public byte[] export(List<ItemStack> data) {

        // Creamos el libro
        try(Workbook book = new XSSFWorkbook();
            ByteArrayOutputStream out = new ByteArrayOutputStream()){

            Sheet hoja1 = book.createSheet("Stack");

            createHeaders(hoja1, headerStyle(book), 0);
            setColumnWith(hoja1, List.of(0,1,2,3,4,5), 4000);
            addValues(hoja1, data, currencyStyle(book), borderedStyle(book));

            // UX
            // Hace que la primera fila (los headers) no se mueva al scrollear.
            hoja1.createFreezePane(0, 1);

            // Establecemos los filtros
            hoja1.setAutoFilter(
                    new CellRangeAddress(0, data.size(), 0, 5)
            );

            // Ajustamos el ancho ideal para las columnas que ocupemos, los indices son las columnas que vamos a ocupar
            for(int i = 0; i < 6; i++){
                hoja1.autoSizeColumn(i);
            }

            book.write(out);

            return out.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Metodos privados
     */

    /**
     * Crear headers
     *
     * @param hoja
     */
    private void createHeaders(Sheet hoja, CellStyle cellStyle, int row){
        Row fila = hoja.createRow(row);

        List<String> headers = List.of("Item_Id", "Nombre", "Cantidad", "Ubicacion", "Costo Unitario", "Total");

        for(int i = 0; i < headers.size(); i++){
            Cell cell = fila.createCell(i);
            cell.setCellValue(headers.get(i));
            cell.setCellStyle(cellStyle);
        }
    }

    /**
     * Creamos el estilo de los headers
     *
     * @param book establecemos el style en el libro
     * @return CellStyle
     */
    private CellStyle headerStyle(Workbook book){
        CellStyle cellStyle = book.createCellStyle();

        // Elegimos color
        cellStyle.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
        // Elegimos patron, en este caso pintamos todo
        cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        // Alineamos al centro
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        // Linea de abajo
        cellStyle.setBorderBottom(BorderStyle.THIN);

        return cellStyle;
    }

    /**
     * Establecemos anchura a las columnas, permitiendo en la lista de indices indicar en que columnas establecer la anchura
     *
     * @param hoja
     * @param indices
     * @param width
     */
    private void setColumnWith(Sheet hoja, List<Integer> indices, int width){
        for (Integer index : indices) {
            hoja.setColumnWidth(index, width);
        }
    }

    /**
     * Inserta en la hoja una fila por cada {@link ItemStack} y asigna sus valores
     * en columnas fijas para representar una tabla.
     *
     * Columnas generadas:
     * 0 -> Id del ItemStack
     * 1 -> Nombre del item
     * 2 -> Cantidad
     * 3 -> Inventario / ubicación
     * 4 -> Precio unitario (formato moneda)
     * 5 -> Precio total (precio * cantidad, formato moneda)
     *
     * Las columnas monetarias utilizan el estilo provisto para que Excel
     * las interprete como valores numéricos y permita operar (sumar, filtrar, etc).
     *
     * @param hoja hoja de Excel donde se escribirán los datos
     * @param datos lista de ItemStack a exportar, cada elemento representa una fila
     * @param currencyStyle estilo reutilizable aplicado a las celdas monetarias
     */
    private void addValues(Sheet hoja, List<ItemStack> datos, CellStyle currencyStyle, CellStyle borderedStyle){
        for(int i = 0; i < datos.size(); i++){
            // Creamos la fila
            Row filaValores = hoja.createRow(i + 1);

            // Asignamos el item correspondiente
            ItemStack item = datos.get(i);

            // Agregamos sus valores
            filaValores.createCell(0).setCellValue(item.getId());
            filaValores.getCell(0).setCellStyle(borderedStyle);

            filaValores.createCell(1).setCellValue(item.getItem().getName());
            filaValores.getCell(1).setCellStyle(borderedStyle);

            filaValores.createCell(2).setCellValue(item.getQuantity());
            filaValores.getCell(2).setCellStyle(borderedStyle);

            filaValores.createCell(3).setCellValue(item.getSlot().getInventory().getName());
            filaValores.getCell(3).setCellStyle(borderedStyle);

            // Precio unitario
            filaValores.createCell(4).setCellValue(item.getItem().getPrice().doubleValue());
            filaValores.getCell(4).setCellStyle(currencyStyle);

            // Total
            filaValores.createCell(5).setCellValue(item.getItem().getPrice().multiply(new BigDecimal(item.getQuantity())).doubleValue());
            filaValores.getCell(5).setCellStyle(currencyStyle);
        }
    }

    /**
     * Crea un {@link CellStyle} reutilizable para representar valores monetarios.
     *
     * El formato aplicado muestra el símbolo "$" y dos decimales. Las celdas que
     * utilicen este estilo serán interpretadas por Excel como números reales,
     * permitiendo operaciones matemáticas (SUMA, PROMEDIO, ordenamientos, etc).
     *
     * IMPORTANTE: el estilo debe crearse una sola vez por Workbook y reutilizarse,
     * ya que Excel tiene un límite de estilos y crearlos por celda degrada el rendimiento.
     *
     * @param book libro de Excel al que pertenecerá el estilo
     * @return CellStyle configurado para valores de moneda
     */
    private CellStyle currencyStyle(Workbook book){
        CellStyle style = book.createCellStyle();
        DataFormat format = book.createDataFormat();

        style.setDataFormat(format.getFormat("\"$\" #,##0.00"));

        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        return style;
    }

    private CellStyle borderedStyle(Workbook book){
        CellStyle style = book.createCellStyle();

        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        return style;
    }
}
