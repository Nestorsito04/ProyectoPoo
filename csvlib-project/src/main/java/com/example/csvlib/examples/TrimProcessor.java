package com.example.csvlib.examples;

import java.util.ArrayList;
import java.util.List;

import com.example.csvlib.model.CsvTable;
import com.example.csvlib.model.DefaultCsvTable;
import com.example.csvlib.processor.CsvProcessor;
import com.example.csvlib.processor.CsvProcessorDecorator;

/**
 * Extensión de ejemplo: elimina espacios en blanco al inicio/fin de cada
 * valor. Pensado para encadenarse antes de otros procesadores, por
 * ejemplo: {@code new UpperCaseProcessor(new TrimProcessor(base))}.
 */
public class TrimProcessor extends CsvProcessorDecorator {

    public TrimProcessor(CsvProcessor wrapped) {
        super(wrapped);
    }

    @Override
    protected CsvTable doProcess(CsvTable table) {
        DefaultCsvTable result = new DefaultCsvTable(table.getHeaders());
        for (List<String> row : table.getRows()) {
            List<String> trimmed = new ArrayList<>();
            for (String value : row) {
                trimmed.add(value == null ? null : value.trim());
            }
            result.addRow(trimmed);
        }
        return result;
    }
}
