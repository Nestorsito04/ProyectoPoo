package com.example.csvlib.examples;

import java.util.ArrayList;
import java.util.List;

import com.example.csvlib.model.CsvTable;
import com.example.csvlib.model.DefaultCsvTable;
import com.example.csvlib.processor.CsvProcessor;
import com.example.csvlib.processor.CsvProcessorDecorator;

/**
 * Extensión de ejemplo (código de usuario, fuera del "core" de la
 * librería) que convierte a mayúsculas todos los valores de la tabla.
 * <p>
 * Nótese que esta clase vive fuera de los paquetes {@code model}, {@code io},
 * {@code print}, {@code processor} y {@code engine} de la librería: es
 * exactamente el tipo de clase que un usuario final escribiría en su
 * propio proyecto para extender el comportamiento sin tocar el código
 * base (demuestra OCP en la práctica).
 */
public class UpperCaseProcessor extends CsvProcessorDecorator {

    public UpperCaseProcessor(CsvProcessor wrapped) {
        super(wrapped);
    }

    @Override
    protected CsvTable doProcess(CsvTable table) {
        List<String> headers = table.getHeaders();
        DefaultCsvTable result = new DefaultCsvTable(headers);

        for (List<String> row : table.getRows()) {
            List<String> upperRow = new ArrayList<>();
            for (String value : row) {
                upperRow.add(value == null ? null : value.toUpperCase());
            }
            result.addRow(upperRow);
        }
        return result;
    }
}
