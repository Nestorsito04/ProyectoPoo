package com.example.csvlib.io;

import com.example.csvlib.exception.CsvProcessingException;
import com.example.csvlib.model.CsvTable;

import java.nio.file.Path;

/**
 * Abstracción responsable de volcar una {@link CsvTable} a un archivo en
 * disco. Solo depende de la interfaz de solo lectura {@link CsvTable}
 * (ISP), ya que escribir no requiere capacidades de mutación.
 */
public interface CsvWriter {

    /**
     * Escribe la tabla en la ruta indicada, sobrescribiendo el archivo si
     * ya existe.
     *
     * @param table    tabla a persistir
     * @param filePath ruta de destino
     * @throws CsvProcessingException si ocurre un error de E/S
     */
    void write(CsvTable table, Path filePath) throws CsvProcessingException;
}
