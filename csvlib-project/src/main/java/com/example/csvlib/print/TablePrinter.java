package com.example.csvlib.print;

import com.example.csvlib.model.CsvTable;

/**
 * Abstracción (Patrón Strategy) responsable de representar visualmente una
 * {@link CsvTable}. La librería incluye {@link ConsoleTablePrinter} como
 * implementación por defecto, pero cualquier usuario puede aportar su
 * propia estrategia de impresión (por ejemplo, en formato Markdown, HTML
 * o JSON) implementando esta interfaz, sin necesidad de tocar el código
 * fuente de la librería (OCP).
 */
public interface TablePrinter {

    /**
     * Imprime la tabla. El destino (consola, archivo, log, etc.) y el
     * formato de salida son responsabilidad exclusiva de la implementación.
     *
     * @param table tabla a representar
     */
    void print(CsvTable table);
}
