package com.example.csvlib.print;

import com.example.csvlib.model.CsvTable;

import java.util.List;

/**
 * Estrategia de impresión por defecto: dibuja la tabla en la consola
 * estándar ({@code System.out}) usando un formato de columnas alineadas
 * al estilo "ASCII table", calculando automáticamente el ancho necesario
 * para cada columna.
 * <p>
 * Responsabilidad única (SRP): esta clase solo sabe convertir una
 * {@link CsvTable} en texto tabular y mostrarlo; no conoce nada sobre cómo
 * se leyó ni cómo se transformó la tabla.
 */
public class ConsoleTablePrinter implements TablePrinter {

    @Override
    public void print(CsvTable table) {
        int[] widths = computeColumnWidths(table);

        printSeparator(widths);
        printRow(table.getHeaders(), widths);
        printSeparator(widths);
        for (List<String> row : table.getRows()) {
            printRow(row, widths);
        }
        printSeparator(widths);
    }

    private int[] computeColumnWidths(CsvTable table) {
        int columns = table.getColumnCount();
        int[] widths = new int[columns];

        List<String> headers = table.getHeaders();
        for (int c = 0; c < columns; c++) {
            widths[c] = headers.get(c).length();
        }

        for (List<String> row : table.getRows()) {
            for (int c = 0; c < columns; c++) {
                widths[c] = Math.max(widths[c], row.get(c).length());
            }
        }
        return widths;
    }

    private void printRow(List<String> values, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int c = 0; c < values.size(); c++) {
            sb.append(' ')
              .append(padRight(values.get(c), widths[c]))
              .append(' ')
              .append('|');
        }
        System.out.println(sb);
    }

    private void printSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int width : widths) {
            sb.append("-".repeat(width + 2)).append('+');
        }
        System.out.println(sb);
    }

    private String padRight(String value, int width) {
        return String.format("%-" + width + "s", value);
    }
}
