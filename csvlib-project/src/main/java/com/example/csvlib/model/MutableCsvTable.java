package com.example.csvlib.model;

import java.util.List;

/**
 * Extiende {@link CsvTable} añadiendo las operaciones de modificación:
 * agregar/quitar filas y columnas.
 * <p>
 * Se separa de {@link CsvTable} siguiendo ISP: un cliente que solo
 * necesita "ver" la tabla (imprimirla, escribirla a disco) depende
 * únicamente de {@code CsvTable}; solo quien necesita transformarla
 * depende de esta interfaz más amplia.
 */
public interface MutableCsvTable extends CsvTable {

    /**
     * Agrega una fila al final de la tabla.
     *
     * @param values valores de la fila; debe tener el mismo número de
     *               elementos que columnas existentes (se rellena con
     *               cadenas vacías si faltan valores).
     */
    void addRow(List<String> values);

    /**
     * Inserta una fila en la posición indicada.
     *
     * @param index  posición (0-based) donde insertar
     * @param values valores de la fila
     */
    void addRow(int index, List<String> values);

    /**
     * Elimina la fila en la posición indicada.
     *
     * @param index posición (0-based) de la fila a eliminar
     */
    void removeRow(int index);

    /**
     * Agrega una columna nueva al final de la tabla.
     *
     * @param header nombre de la columna
     * @param values valores de la columna (uno por fila existente)
     */
    void addColumn(String header, List<String> values);

    /**
     * Inserta una columna en la posición indicada.
     *
     * @param index  posición (0-based) donde insertar
     * @param header nombre de la columna
     * @param values valores de la columna
     */
    void addColumn(int index, String header, List<String> values);

    /**
     * Elimina una columna por nombre.
     *
     * @param header nombre de la columna a eliminar
     */
    void removeColumn(String header);

    /**
     * Elimina una columna por índice.
     *
     * @param index posición (0-based) de la columna a eliminar
     */
    void removeColumn(int index);

    /**
     * Modifica el valor de una celda existente.
     *
     * @param row   fila (0-based)
     * @param col   columna (0-based)
     * @param value nuevo valor
     */
    void setValue(int row, int col, String value);
}
