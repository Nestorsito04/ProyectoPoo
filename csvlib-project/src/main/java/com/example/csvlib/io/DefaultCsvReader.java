package com.example.csvlib.io;

import com.example.csvlib.exception.CsvProcessingException;
import com.example.csvlib.model.DefaultCsvTable;
import com.example.csvlib.model.MutableCsvTable;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación por defecto de {@link CsvReader}.
 * <p>
 * Soporta un delimitador configurable (coma por defecto), reconoce campos
 * entre comillas dobles (incluyendo comillas escapadas como {@code ""}) y
 * permite indicar el {@link Charset} de lectura. Esta clase tiene una
 * única responsabilidad: parsear texto CSV y construir un
 * {@link MutableCsvTable} (SRP).
 * <p>
 * Si un usuario de la librería necesita un formato distinto (por ejemplo
 * TSV o un CSV con encabezados en varias líneas), puede implementar su
 * propio {@link CsvReader} sin tocar esta clase (OCP), y la librería lo
 * aceptará igualmente porque {@code CsvEngine} solo conoce la abstracción.
 */
public class DefaultCsvReader implements CsvReader {

    private final char delimiter;
    private final Charset charset;

    public DefaultCsvReader() {
        this(',', StandardCharsets.UTF_8);
    }

    public DefaultCsvReader(char delimiter, Charset charset) {
        this.delimiter = delimiter;
        this.charset = charset;
    }

    @Override
    public MutableCsvTable read(Path filePath) throws CsvProcessingException {
        List<String> lines;
        try {
            lines = Files.readAllLines(filePath, charset);
        } catch (IOException e) {
            throw new CsvProcessingException("No se pudo leer el archivo: " + filePath, e);
        }

        if (lines.isEmpty()) {
            throw new CsvProcessingException("El archivo CSV está vacío: " + filePath);
        }

        List<String> headers = parseLine(lines.get(0));
        DefaultCsvTable table = new DefaultCsvTable(headers);

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            table.addRow(parseLine(line));
        }
        return table;
    }

    /**
     * Parsea una línea de texto CSV respetando comillas dobles.
     */
    private List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (insideQuotes) {
                if (c == '"') {
                    boolean isEscapedQuote = (i + 1 < line.length()) && line.charAt(i + 1) == '"';
                    if (isEscapedQuote) {
                        current.append('"');
                        i++;
                    } else {
                        insideQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    insideQuotes = true;
                } else if (c == delimiter) {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
