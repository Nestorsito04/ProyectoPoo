package com.example.csvlib.io;

import com.example.csvlib.exception.CsvProcessingException;
import com.example.csvlib.model.CsvTable;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Implementación por defecto de {@link CsvWriter}. Escribe la tabla en
 * formato CSV estándar (delimitador coma), citando entre comillas dobles
 * los valores que contengan el delimitador, comillas o saltos de línea.
 */
public class DefaultCsvWriter implements CsvWriter {

    private final char delimiter;

    public DefaultCsvWriter() {
        this(',');
    }

    public DefaultCsvWriter(char delimiter) {
        this.delimiter = delimiter;
    }

    @Override
    public void write(CsvTable table, Path filePath) throws CsvProcessingException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write(toLine(table.getHeaders()));
            writer.newLine();
            for (List<String> row : table.getRows()) {
                writer.write(toLine(row));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new CsvProcessingException("No se pudo escribir el archivo: " + filePath, e);
        }
    }

    private String toLine(List<String> values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(delimiter);
            }
            sb.append(escape(values.get(i)));
        }
        return sb.toString();
    }

    private String escape(String value) {
        boolean needsQuoting = value.indexOf(delimiter) >= 0
                || value.contains("\"")
                || value.contains("\n");
        if (!needsQuoting) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
