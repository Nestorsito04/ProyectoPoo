package com.example.demo;

import com.example.csvlib.engine.CsvEngine;
import com.example.csvlib.examples.ColumnFilterProcessor;
import com.example.csvlib.examples.MarkdownTablePrinter;
import com.example.csvlib.examples.TrimProcessor;
import com.example.csvlib.examples.UpperCaseProcessor;
import com.example.csvlib.model.MutableCsvTable;
import com.example.csvlib.processor.IdentityCsvProcessor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Programa de demostración: crea un CSV de ejemplo, lo carga con la
 * librería, agrega/quita filas y columnas, lo imprime con la estrategia
 * por defecto y luego lo vuelve a imprimir usando extensiones propias
 * (sin modificar ni una clase de {@code com.example.csvlib}).
 */
public class App {

    public static void main(String[] args) throws Exception {
        Path tempFile = Files.createTempFile("demo", ".csv");
        Files.writeString(tempFile, String.join("\n",
                "nombre,edad,ciudad",
                "ana,23,quito",
                "luis,31,cuenca",
                "maria,27,guayaquil"
        ));

        // 1) Configuración básica: solo implementaciones por defecto.
        CsvEngine engine = CsvEngine.builder().build();

        // 2) Obtener el archivo csv y crear el objeto que lo representa.
        MutableCsvTable table = engine.load(tempFile);

        System.out.println("Tabla original:");
        engine.print(table);

        // 3) Agregar/quitar filas y columnas.
        table.addRow(List.of("pedro", "40", "loja"));
        table.addColumn("pais", List.of("EC", "EC", "EC", "EC"));
        table.removeColumn("ciudad");

        System.out.println("\nTabla tras editar filas/columnas:");
        engine.print(table);

        // 4) Extender capacidades con código propio (sin tocar la librería):
        //    encadenamos TrimProcessor -> UpperCaseProcessor usando el
        //    patrón Decorator, y cambiamos la estrategia de impresión.
        CsvEngine engineExtendido = CsvEngine.builder()
                .withProcessor(
                        new UpperCaseProcessor(
                                new TrimProcessor(
                                        new IdentityCsvProcessor())))
                .withPrinter(new MarkdownTablePrinter())
                .build();

        System.out.println("\nTabla procesada con extensiones propias (Markdown + mayúsculas):");
        engineExtendido.print(table);

        // 5) Otra extensión: filtrar columnas visibles sin alterar la tabla original.
        CsvEngine engineFiltrado = CsvEngine.builder()
                .withProcessor(new ColumnFilterProcessor(new IdentityCsvProcessor(), Set.of("nombre", "pais")))
                .build();

        System.out.println("\nVista filtrada (solo nombre y pais):");
        engineFiltrado.print(table);

        Files.deleteIfExists(tempFile);
    }
}
