package com.example.csvlib.model;

import java.util.List;

/**
 * Representa, en modo de solo lectura, la estructura tabular de un archivo CSV.
 * <p>
 * Esta interfaz se mantiene deliberadamente pequeña (Principio de Segregación
 * de Interfaces - ISP) para que cualquier cliente que solo necesite <b>leer</b>
 * datos (por ejemplo un {@code TablePrinter} o un {@code CsvWriter}) no se vea
 * obligado a depender de métodos de mutación que nunca usará.
 * <p>
 * Todas las implementaciones deben respetar el mismo contrato de acceso para
 * poder ser intercambiadas sin romper el comportamiento esperado por el
 * cliente (Principio de Sustitución de Liskov - LSP).
 */
public interface CsvTable {

    /**
     * @return lista inmutable con los nombres de las columnas, en orden.
     */
    List<String> getHeaders();

    /**
     * @return lista inmutable de filas; cada fila es, a su vez, una lista
     *         inmutable de valores en formato String.
     */
    List<List<String>> getRows();

    /**
     * @return número total de filas de datos (sin contar la cabecera).
     */
    int getRowCount();

    /**
     * @return número total de columnas.
     */
    int getColumnCount();

    /**
     * Obtiene el valor de una celda por posición.
     *
     * @param row fila (0-based)
     * @param col columna (0-based)
     * @return valor almacenado como String
     */
    String getValue(int row, int col);

    /**
     * Obtiene el valor de una celda usando el nombre de la columna.
     *
     * @param row        fila (0-based)
     * @param columnName nombre de la columna, tal como aparece en la cabecera
     * @return valor almacenado como String
     */
    String getValue(int row, String columnName);

    /**
     * @param columnName nombre de columna a buscar
     * @return índice (0-based) de la columna o -1 si no existe
     */
    int indexOfColumn(String columnName);
}
