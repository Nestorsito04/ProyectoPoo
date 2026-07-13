package com.example.csvlib.processor;

import com.example.csvlib.model.CsvTable;

/**
 * Implementación neutra de {@link CsvProcessor}: devuelve la tabla tal cual
 * la recibió, sin ninguna transformación. Se usa como valor por defecto en
 * {@code CsvEngineBuilder} cuando el usuario no necesita procesamiento
 * adicional, evitando así comprobaciones de {@code null} en el resto de la
 * librería.
 */
public class IdentityCsvProcessor implements CsvProcessor {

    @Override
    public CsvTable process(CsvTable table) {
        return table;
    }
}
