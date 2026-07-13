package com.example.csvlib.processor;

import com.example.csvlib.model.CsvTable;

import java.util.Objects;

/**
 * Clase base abstracta que implementa el Patrón Decorator sobre
 * {@link CsvProcessor}.
 * <p>
 * Permite "envolver" un procesador existente con lógica adicional,
 * formando una cadena de responsabilidades de transformaciones que se
 * ejecutan en orden (primero el procesador envuelto, luego la lógica
 * propia de la subclase). Esto es lo que le da a la librería su capacidad
 * de <b>extensión sin modificación</b>: cada nueva funcionalidad se agrega
 * creando una nueva subclase de {@code CsvProcessorDecorator}, nunca
 * tocando las clases existentes (OCP).
 * <p>
 * Ejemplo de encadenamiento:
 * <pre>{@code
 * CsvProcessor pipeline =
 *     new UpperCaseProcessor(
 *         new TrimProcessor(
 *             new IdentityCsvProcessor()));
 * CsvTable resultado = pipeline.process(tablaOriginal);
 * }</pre>
 */
public abstract class CsvProcessorDecorator implements CsvProcessor {

    protected final CsvProcessor wrapped;

    protected CsvProcessorDecorator(CsvProcessor wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "El procesador envuelto no puede ser null");
    }

    @Override
    public final CsvTable process(CsvTable table) {
        CsvTable intermediate = wrapped.process(table);
        return doProcess(intermediate);
    }

    /**
     * Lógica de transformación propia de la subclase concreta. Se ejecuta
     * después de que el procesador envuelto haya hecho su parte.
     *
     * @param table tabla resultante del procesador envuelto
     * @return tabla transformada por esta capa del decorador
     */
    protected abstract CsvTable doProcess(CsvTable table);
}
