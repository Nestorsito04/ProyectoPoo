package com.example.csvlib.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementación estándar de {@link MutableCsvTable}, respaldada por
 * estructuras {@link ArrayList} en memoria. Todas las celdas se representan
 * como {@code String}, tal como exige el requisito base de la librería.
 * <p>
 * Esta clase tiene una única responsabilidad (SRP): almacenar y dar acceso
 * a los datos tabulares. No sabe leer archivos, no sabe imprimir y no sabe
 * transformar datos; esas responsabilidades viven en otras clases
 * ({@code CsvReader}, {@code TablePrinter}, {@code CsvProcessor}).
 */
public class DefaultCsvTable implements MutableCsvTable {

    private final List<String> headers;
    private final List<List<String>> rows;

    public DefaultCsvTable(List<String> headers) {
        this.headers = new ArrayList<>(headers);
        this.rows = new ArrayList<>();
    }

    public DefaultCsvTable(List<String> headers, List<List<String>> rows) {
        this.headers = new ArrayList<>(headers);
        this.rows = new ArrayList<>();
        for (List<String> row : rows) {
            this.rows.add(new ArrayList<>(row));
        }
    }

    @Override
    public List<String> getHeaders() {
        return Collections.unmodifiableList(headers);
    }

    @Override
    public List<List<String>> getRows() {
        List<List<String>> copy = new ArrayList<>();
        for (List<String> row : rows) {
            copy.add(Collections.unmodifiableList(row));
        }
        return Collections.unmodifiableList(copy);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return headers.size();
    }

    @Override
    public String getValue(int row, int col) {
        validateRowIndex(row);
        validateColumnIndex(col);
        return rows.get(row).get(col);
    }

    @Override
    public String getValue(int row, String columnName) {
        int col = indexOfColumn(columnName);
        if (col == -1) {
            throw new IllegalArgumentException("Columna no encontrada: " + columnName);
        }
        return getValue(row, col);
    }

    @Override
    public int indexOfColumn(String columnName) {
        return headers.indexOf(columnName);
    }

    @Override
    public void addRow(List<String> values) {
        addRow(rows.size(), values);
    }

    @Override
    public void addRow(int index, List<String> values) {
        List<String> normalized = new ArrayList<>(values);
        while (normalized.size() < headers.size()) {
            normalized.add("");
        }
        if (normalized.size() > headers.size()) {
            normalized = new ArrayList<>(normalized.subList(0, headers.size()));
        }
        rows.add(index, normalized);
    }

    @Override
    public void removeRow(int index) {
        validateRowIndex(index);
        rows.remove(index);
    }

    @Override
    public void addColumn(String header, List<String> values) {
        addColumn(headers.size(), header, values);
    }

    @Override
    public void addColumn(int index, String header, List<String> values) {
        headers.add(index, header);
        for (int i = 0; i < rows.size(); i++) {
            String value = (i < values.size()) ? values.get(i) : "";
            rows.get(i).add(index, value);
        }
    }

    @Override
    public void removeColumn(String header) {
        int index = indexOfColumn(header);
        if (index == -1) {
            throw new IllegalArgumentException("Columna no encontrada: " + header);
        }
        removeColumn(index);
    }

    @Override
    public void removeColumn(int index) {
        validateColumnIndex(index);
        headers.remove(index);
        for (List<String> row : rows) {
            row.remove(index);
        }
    }

    @Override
    public void setValue(int row, int col, String value) {
        validateRowIndex(row);
        validateColumnIndex(col);
        rows.get(row).set(col, value);
    }

    private void validateRowIndex(int index) {
        if (index < 0 || index >= rows.size()) {
            throw new IndexOutOfBoundsException("Fila fuera de rango: " + index);
        }
    }

    private void validateColumnIndex(int index) {
        if (index < 0 || index >= headers.size()) {
            throw new IndexOutOfBoundsException("Columna fuera de rango: " + index);
        }
    }
}
