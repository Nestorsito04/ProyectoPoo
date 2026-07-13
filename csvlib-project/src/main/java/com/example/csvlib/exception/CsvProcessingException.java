package com.example.csvlib.exception;

/**
 * Excepción no verificada (unchecked) que envuelve cualquier error ocurrido
 * durante la lectura, escritura o procesamiento de un archivo CSV.
 * <p>
 * Se centraliza en un único tipo para que los clientes de la librería no
 * tengan que lidiar con múltiples tipos de excepciones de bajo nivel
 * (IOException, NumberFormatException, etc.), manteniendo así una API
 * limpia y desacoplada de los detalles de implementación.
 */
public class CsvProcessingException extends RuntimeException {

    public CsvProcessingException(String message) {
        super(message);
    }

    public CsvProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
