package com.example.csvlib.examples;

import com.example.csvlib.model.CsvTable;
import com.example.csvlib.model.DefaultCsvTable;
import com.example.csvlib.processor.CsvProcessor;
import com.example.csvlib.processor.CsvProcessorDecorator;

import java.util.List;
import java.util.Set;

/**
 * Extensión de ejemplo: produce una copia de la tabla que solo conserva
 * las columnas indicadas por el usuario. Útil para generar "vistas"
 * reducidas de un CSV grande sin modificar la tabla original.
 */
public class ColumnFilterProcessor extends CsvProcessorDecorator {

    private final Set<String> columnsToKeep;

    public ColumnFilterProcessor(CsvProcessor wrapped, Set<String> columnsToKeep) {
        super(wrapped);
        this.columnsToKeep = columnsToKeep;
    }

    @Override
    protected CsvTable doProcess(CsvTable table) {
        List<String> headers = table.getHeaders();

        DefaultCsvTable result = new DefaultCsvTable(headers.stream()
                .filter(columnsToKeep::contains)
                .toList());

        for (List<String> row : table.getRows()) {
            java.util.List<String> filteredRow = new java.util.ArrayList<>();
            for (int c = 0; c < headers.size(); c++) {
                if (columnsToKeep.contains(headers.get(c))) {
                    filteredRow.add(row.get(c));
                }
            }
            result.addRow(filteredRow);
        }
        return result;
    }
}
