package com.example.csvlib.io;

import com.example.csvlib.exception.CsvProcessingException;
import com.example.csvlib.model.MutableCsvTable;

import java.nio.file.Path;

/**
 * Abstracción responsable de convertir un archivo CSV en un
 * {@link MutableCsvTable}.
 * <p>
 * Al ser una interfaz, {@code CsvEngine} depende de esta abstracción y no
 * de una implementación concreta (Principio de Inversión de Dependencias -
 * DIP). Esto permite, por ejemplo, sustituir el lector por defecto por uno
 * que soporte otros delimitadores, otra codificación de caracteres, o que
 * lea desde una fuente distinta (red, base de datos, etc.) sin modificar
 * ni una línea del resto de la librería (Principio de Abierto/Cerrado - OCP).
 */
public interface CsvReader {

    /**
     * Lee el archivo indicado y construye una tabla en memoria.
     *
     * @param filePath ruta del archivo CSV
     * @return una tabla mutable con los datos leídos
     * @throws CsvProcessingException si el archivo no existe o no puede
     *         ser interpretado como CSV válido
     */
    MutableCsvTable read(Path filePath) throws CsvProcessingException;
}
