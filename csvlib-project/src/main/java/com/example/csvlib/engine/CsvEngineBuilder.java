package com.example.csvlib.engine;

import com.example.csvlib.io.CsvReader;
import com.example.csvlib.io.CsvWriter;
import com.example.csvlib.io.DefaultCsvReader;
import com.example.csvlib.io.DefaultCsvWriter;
import com.example.csvlib.print.ConsoleTablePrinter;
import com.example.csvlib.print.TablePrinter;
import com.example.csvlib.processor.CsvProcessor;
import com.example.csvlib.processor.IdentityCsvProcessor;

/**
 * Construye instancias de {@link CsvEngine} (Patrón Builder).
 * <p>
 * Provee implementaciones por defecto razonables para las cuatro
 * dependencias de {@code CsvEngine}, de modo que un usuario nuevo pueda
 * escribir simplemente:
 * <pre>{@code
 * CsvEngine engine = CsvEngine.builder().build();
 * }</pre>
 * y obtener una librería funcional sin configurar nada. Al mismo tiempo,
 * cualquiera de las piezas puede sustituirse de forma independiente:
 * <pre>{@code
 * CsvEngine engine = CsvEngine.builder()
 *         .withPrinter(new MarkdownTablePrinter())
 *         .withProcessor(new UpperCaseProcessor(new IdentityCsvProcessor()))
 *         .build();
 * }</pre>
 * Este es el mecanismo concreto mediante el cual la librería cumple el
 * requisito de "extender sus capacidades... mediante código propio sin
 * alterar su propio código": el usuario nunca edita las clases de la
 * librería, solo le entrega al builder sus propias implementaciones de
 * las interfaces públicas.
 */
public class CsvEngineBuilder {

    private CsvReader reader = new DefaultCsvReader();
    private CsvWriter writer = new DefaultCsvWriter();
    private TablePrinter printer = new ConsoleTablePrinter();
    private CsvProcessor processor = new IdentityCsvProcessor();

    public CsvEngineBuilder withReader(CsvReader reader) {
        this.reader = reader;
        return this;
    }

    public CsvEngineBuilder withWriter(CsvWriter writer) {
        this.writer = writer;
        return this;
    }

    public CsvEngineBuilder withPrinter(TablePrinter printer) {
        this.printer = printer;
        return this;
    }

    public CsvEngineBuilder withProcessor(CsvProcessor processor) {
        this.processor = processor;
        return this;
    }

    public CsvEngine build() {
        return new CsvEngine(reader, writer, printer, processor);
    }
}
