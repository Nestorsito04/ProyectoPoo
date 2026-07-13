package com.example.csvlib.engine;

import com.example.csvlib.io.CsvReader;
import com.example.csvlib.io.CsvWriter;
import com.example.csvlib.model.CsvTable;
import com.example.csvlib.model.MutableCsvTable;
import com.example.csvlib.print.TablePrinter;
import com.example.csvlib.processor.CsvProcessor;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Punto de entrada principal de la librería (Patrón Facade).
 * <p>
 * {@code CsvEngine} orquesta la lectura, edición, procesamiento e
 * impresión de archivos CSV, pero <b>no implementa ninguna de esas
 * operaciones directamente</b>: delega en cuatro abstracciones que recibe
 * por constructor ({@link CsvReader}, {@link CsvWriter}, {@link TablePrinter}
 * y {@link CsvProcessor}).
 * <p>
 * Esto es una aplicación directa del Principio de Inversión de
 * Dependencias (DIP): el módulo de alto nivel ({@code CsvEngine}) no
 * depende de módulos de bajo nivel (lectores/escritores/impresores
 * concretos), sino de abstracciones. Quien sí decide qué implementación
 * concreta usar es {@link CsvEngineBuilder}, manteniendo a esta clase
 * totalmente independiente de los detalles.
 * <p>
 * Gracias a este diseño, agregar una nueva capacidad (nuevo formato de
 * lectura, nuevo estilo de impresión, nueva transformación) nunca requiere
 * modificar {@code CsvEngine}: basta con inyectar una nueva implementación
 * de la interfaz correspondiente (OCP).
 */
public class CsvEngine {

    private final CsvReader reader;
    private final CsvWriter writer;
    private final TablePrinter printer;
    private final CsvProcessor processor;

    CsvEngine(CsvReader reader, CsvWriter writer, TablePrinter printer, CsvProcessor processor) {
        this.reader = Objects.requireNonNull(reader);
        this.writer = Objects.requireNonNull(writer);
        this.printer = Objects.requireNonNull(printer);
        this.processor = Objects.requireNonNull(processor);
    }

    /**
     * Carga un archivo CSV y construye un objeto que lo representa.
     *
     * @param filePath ruta del archivo
     * @return tabla mutable, lista para agregar/quitar filas o columnas
     */
    public MutableCsvTable load(Path filePath) {
        return reader.read(filePath);
    }

    /**
     * Persiste la tabla en disco usando el {@link CsvWriter} configurado.
     *
     * @param table    tabla a guardar
     * @param filePath ruta de destino
     */
    public void save(CsvTable table, Path filePath) {
        writer.write(table, filePath);
    }

    /**
     * Aplica la cadena de {@link CsvProcessor} configurada e imprime el
     * resultado usando el {@link TablePrinter} configurado.
     *
     * @param table tabla a mostrar
     */
    public void print(CsvTable table) {
        CsvTable processed = processor.process(table);
        printer.print(processed);
    }

    /**
     * Aplica únicamente la cadena de procesamiento configurada, sin
     * imprimir, útil cuando el usuario quiere obtener la tabla resultante
     * para seguir operando sobre ella.
     *
     * @param table tabla de entrada
     * @return tabla resultante tras aplicar el/los procesador(es)
     */
    public CsvTable process(CsvTable table) {
        return processor.process(table);
    }

    public static CsvEngineBuilder builder() {
        return new CsvEngineBuilder();
    }
}
