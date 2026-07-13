# csvlib

Librería Java **extensible** para el procesamiento de archivos CSV, diseñada siguiendo los principios **SOLID** y los patrones de diseño **Strategy**, **Decorator**, **Builder** y **Facade**.

Permite:

- Cargar un archivo `.csv` y representarlo como un objeto en memoria (`MutableCsvTable`).
- Agregar y quitar filas y columnas de ese objeto.
- Imprimir la tabla en pantalla.
- **Extender cualquiera de esas capacidades con código propio, sin modificar el código fuente de la librería.**

---

## 1. Requisitos

- Java 17 o superior.
- Maven 3.8+ (opcional, solo para compilar/empaquetar con el `pom.xml` incluido).

---

## 2. Instalación

### Opción A — Usar el `.jar` ya compilado

Agrega `csvlib-1.0.0.jar` al classpath de tu proyecto.

```bash
javac -cp csvlib-1.0.0.jar MiPrograma.java
java  -cp csvlib-1.0.0.jar:. MiPrograma
```

### Opción B — Compilar desde el código fuente

```bash
mvn clean package
# genera target/csvlib-1.0.0.jar
```

### Opción C — Como dependencia Maven (proyecto multi-módulo local)

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>csvlib</artifactId>
    <version>1.0.0</version>
</dependency>
```

---

## 3. Uso básico

```java
import com.example.csvlib.engine.CsvEngine;
import com.example.csvlib.model.MutableCsvTable;

import java.nio.file.Path;
import java.util.List;

public class Ejemplo {
    public static void main(String[] args) {
        // 1. Crear el motor con la configuración por defecto
        CsvEngine engine = CsvEngine.builder().build();

        // 2. Cargar el archivo y obtener el objeto que lo representa
        MutableCsvTable tabla = engine.load(Path.of("datos.csv"));

        // 3. Imprimir la tabla tal cual quedó cargada
        engine.print(tabla);

        // 4. Editar filas y columnas
        tabla.addRow(List.of("pedro", "40", "loja"));
        tabla.addColumn("pais", List.of("EC", "EC", "EC", "EC"));
        tabla.removeColumn("ciudad");
        tabla.removeRow(0);

        // 5. Volver a imprimir con los cambios aplicados
        engine.print(tabla);

        // 6. Guardar el resultado en un nuevo archivo
        engine.save(tabla, Path.of("datos_editados.csv"));
    }
}
```

Salida típica en consola (`ConsoleTablePrinter`, la estrategia de impresión por defecto):

```
+--------+------+------+
| nombre | edad | pais |
+--------+------+------+
| luis   | 31   | EC   |
| maria  | 27   | EC   |
| pedro  | 40   | EC   |
+--------+------+------+
```

### 3.1 API del objeto tabla (`MutableCsvTable`)

| Método | Descripción |
|---|---|
| `addRow(List<String> values)` | Agrega una fila al final |
| `addRow(int index, List<String> values)` | Inserta una fila en la posición indicada |
| `removeRow(int index)` | Elimina la fila en esa posición |
| `addColumn(String header, List<String> values)` | Agrega una columna al final |
| `addColumn(int index, String header, List<String> values)` | Inserta una columna en la posición indicada |
| `removeColumn(String header)` / `removeColumn(int index)` | Elimina una columna por nombre o índice |
| `setValue(int row, int col, String value)` | Modifica una celda puntual |
| `getValue(int row, int col)` / `getValue(int row, String columnName)` | Lee una celda |
| `getHeaders()` / `getRows()` | Acceso de solo lectura a toda la tabla |

---

## 4. Cómo extender la librería SIN modificar su código

El diseño de `csvlib` está pensado para que **nunca tengas que tocar los paquetes `com.example.csvlib.*`**. Todo lo que necesitas es implementar una de sus cuatro interfaces públicas e inyectar tu clase mediante `CsvEngineBuilder`. Esto es posible porque la librería aplica el **principio de abierto/cerrado (OCP)**: está cerrada para modificación, pero abierta para extensión.

Las cuatro interfaces extensibles son:

| Interfaz | Qué controla | Método a implementar |
|---|---|---|
| `CsvProcessor` | Transformar/editar los datos antes de imprimirlos o guardarlos | `CsvTable process(CsvTable table)` |
| `TablePrinter` | Cómo se muestra la tabla (destino y formato) | `void print(CsvTable table)` |
| `CsvReader` | Cómo se interpreta el archivo de entrada | `MutableCsvTable read(Path filePath)` |
| `CsvWriter` | Cómo se serializa la tabla a disco | `void write(CsvTable table, Path filePath)` |

### 4.1 Extender el procesamiento con `CsvProcessor` (Strategy)

La forma más simple: implementar la interfaz directamente (es `@FunctionalInterface`, así que puedes usar una lambda).

```java
import com.example.csvlib.processor.CsvProcessor;
import com.example.csvlib.engine.CsvEngine;

CsvProcessor quitarAcentos = table -> {
    // tu propia lógica de transformación aquí
    return table;
};

CsvEngine engine = CsvEngine.builder()
        .withProcessor(quitarAcentos)
        .build();
```

### 4.2 Encadenar varias transformaciones con `CsvProcessorDecorator` (Decorator)

Si tu extensión debe **combinarse** con otras (por ejemplo: recortar espacios, luego pasar a mayúsculas, luego filtrar columnas), extiende la clase abstracta `CsvProcessorDecorator` en lugar de implementar `CsvProcessor` directamente:

```java
package com.tuempresa.extensiones;

import com.example.csvlib.model.CsvTable;
import com.example.csvlib.model.DefaultCsvTable;
import com.example.csvlib.processor.CsvProcessor;
import com.example.csvlib.processor.CsvProcessorDecorator;

import java.util.List;

public class ReemplazarNulosProcessor extends CsvProcessorDecorator {

    public ReemplazarNulosProcessor(CsvProcessor wrapped) {
        super(wrapped); // delega en el procesador anterior de la cadena
    }

    @Override
    protected CsvTable doProcess(CsvTable table) {
        DefaultCsvTable resultado = new DefaultCsvTable(table.getHeaders());
        for (List<String> fila : table.getRows()) {
            resultado.addRow(fila.stream()
                    .map(v -> (v == null || v.isBlank()) ? "N/A" : v)
                    .toList());
        }
        return resultado;
    }
}
```

Y luego lo combinas con otros decoradores (propios o incluidos en `com.example.csvlib.examples`) simplemente anidándolos:

```java
CsvProcessor pipeline = new ReemplazarNulosProcessor(
        new UpperCaseProcessor(
            new TrimProcessor(
                new IdentityCsvProcessor())));

CsvEngine engine = CsvEngine.builder()
        .withProcessor(pipeline)
        .build();
```

El orden importa: cada decorador ejecuta primero al que envuelve (`wrapped`) y luego aplica su propia lógica, de adentro hacia afuera.

### 4.3 Cambiar el formato de impresión con `TablePrinter` (Strategy)

```java
package com.tuempresa.extensiones;

import com.example.csvlib.model.CsvTable;
import com.example.csvlib.print.TablePrinter;

public class JsonTablePrinter implements TablePrinter {
    @Override
    public void print(CsvTable table) {
        // arma y muestra tu propio formato (JSON, HTML, log, etc.)
    }
}
```

```java
CsvEngine engine = CsvEngine.builder()
        .withPrinter(new JsonTablePrinter())
        .build();
```

### 4.4 Soportar otro formato de entrada/salida con `CsvReader` / `CsvWriter`

```java
CsvEngine engine = CsvEngine.builder()
        .withReader(new DefaultCsvReader(';', StandardCharsets.ISO_8859_1)) // CSV con ; y otra codificación
        .build();
```

O implementa tu propio `CsvReader`/`CsvWriter` desde cero (por ejemplo, para leer TSV o un CSV con formato particular) y pásalo igual con `.withReader(...)` / `.withWriter(...)`.

### 4.5 Regla de oro

> Si necesitas una nueva capacidad, **crea una clase nueva que implemente `CsvProcessor`, `TablePrinter`, `CsvReader` o `CsvWriter`** (o que extienda `CsvProcessorDecorator`) en tu propio paquete, e inyéctala en `CsvEngine.builder()`. Nunca necesitas editar ni recompilar los paquetes internos de `csvlib`.

---

## 5. Ejemplos incluidos

El paquete `com.example.csvlib.examples` contiene extensiones de referencia, construidas exactamente igual a como lo haría un consumidor externo de la librería:

| Clase | Tipo de extensión | Qué hace |
|---|---|---|
| `UpperCaseProcessor` | `CsvProcessorDecorator` | Convierte todos los valores a mayúsculas |
| `TrimProcessor` | `CsvProcessorDecorator` | Recorta espacios en blanco de cada celda |
| `ColumnFilterProcessor` | `CsvProcessorDecorator` | Genera una vista con solo las columnas indicadas |
| `MarkdownTablePrinter` | `TablePrinter` | Imprime la tabla en formato Markdown |

Puedes ejecutar la demo completa (`com.example.demo.App`) para ver todas estas extensiones en acción:

```bash
mvn -q compile exec:java -Dexec.mainClass=com.example.demo.App
# o bien, usando el jar ya empaquetado:
java -jar csvlib-1.0.0.jar
```

---

## 6. Estructura del proyecto

```
com.example.csvlib
├── model        → CsvTable, MutableCsvTable, DefaultCsvTable
├── io           → CsvReader, CsvWriter y sus implementaciones por defecto
├── print        → TablePrinter, ConsoleTablePrinter
├── processor    → CsvProcessor (Strategy), CsvProcessorDecorator (Decorator)
├── engine       → CsvEngine (Facade), CsvEngineBuilder (Builder)
├── exception    → CsvProcessingException
└── examples     → extensiones de ejemplo (código "de usuario")
```

Para el detalle de diseño (principios SOLID aplicados, patrones de diseño y diagrama de clases completo), consulta el informe adjunto `Informe_csvlib.docx`.

---

## 7. Manejo de errores

Todas las operaciones de la librería lanzan `com.example.csvlib.exception.CsvProcessingException` (una `RuntimeException`) ante archivos inválidos o errores de E/S, para no forzar al consumidor a manejar múltiples tipos de excepciones de bajo nivel.

```java
try {
    MutableCsvTable tabla = engine.load(Path.of("no_existe.csv"));
} catch (CsvProcessingException e) {
    System.err.println("No se pudo procesar el CSV: " + e.getMessage());
}
```

