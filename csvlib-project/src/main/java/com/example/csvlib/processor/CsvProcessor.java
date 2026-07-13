package com.example.csvlib.processor;

import com.example.csvlib.model.CsvTable;

/**
 * Punto de extensión principal de la librería (Patrón Strategy).
 * <p>
 * Un {@code CsvProcessor} recibe una tabla y devuelve otra tabla (puede ser
 * la misma referencia modificada, o una nueva). Esta es la abstracción que
 * los usuarios de la librería deben implementar para "modificar el
 * resultado final" de las operaciones de la librería con código propio,
 * cumpliendo el requisito de extensibilidad sin alterar el código base
 * (OCP).
 * <p>
 * Cualquier implementación debe poder sustituir a otra sin romper el
 * comportamiento esperado por {@code CsvEngine} (LSP): siempre recibe una
 * {@link CsvTable} válida y siempre debe devolver una {@link CsvTable}
 * válida (nunca {@code null}).
 */
@FunctionalInterface
public interface CsvProcessor {

    /**
     * Procesa/transforma la tabla recibida.
     *
     * @param table tabla de entrada (nunca {@code null})
     * @return tabla resultante (nunca {@code null})
     */
    CsvTable process(CsvTable table);
}
