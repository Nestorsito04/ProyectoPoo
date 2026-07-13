package com.example.csvlib.examples;

import java.util.List;

import com.example.csvlib.model.CsvTable;
import com.example.csvlib.print.TablePrinter;

/**
 * Extensión de ejemplo: implementación alternativa de {@link TablePrinter}
 * que imprime la tabla en formato Markdown (útil para pegar el resultado
 * en un README, un Issue de GitHub, etc.).
 * <p>
 * Es intercambiable con {@code ConsoleTablePrinter} sin que
 * {@code CsvEngine} necesite cambiar (LSP + OCP): basta con inyectarla en
 * el builder con {@code .withPrinter(new MarkdownTablePrinter())}.
 */
public class MarkdownTablePrinter implements TablePrinter {

    @Override
    public void print(CsvTable table) {
        System.out.println(toMarkdownRow(table.getHeaders()));
        System.out.println(toSeparatorRow(table.getColumnCount()));
        for (List<String> row : table.getRows()) {
            System.out.println(toMarkdownRow(row));
        }
    }

    private String toMarkdownRow(List<String> values) {
        return "| " + String.join(" | ", values) + " |";
    }

    private String toSeparatorRow(int columns) {
        return "|" + " --- |".repeat(columns);
    }
}
