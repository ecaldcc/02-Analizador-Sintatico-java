
# Compilador - Analizador Sintactico Predictivo LL(1)

Este proyecto implementa las primeras fases de un compilador, con un enfoque en el **analisis lexico y la construccion de un analizador sintactico predictivo LL(1)**. El objetivo principal es procesar una gramática libre de contexto, validar su estructura y generar una tabla de análisis para determinar si una cadena de entrada pertenece al lenguaje definido.

## Componentes del Proyecto

El proyecto está organizado en dos clases principales que colaboran para lograr el analisis:

### `Analizador.java` (Pre-procesador de la Gramatica)

Esta clase actua como el primer eslabón del proceso. Su rol es **leer, validar y clasificar la gramatica de entrada**.

-   **Analisis Lexico de la Gramatica**: Interpreta una cadena de texto para identificar y separar sus componentes.
-   **Clasificacion de Simbolos**: Identifica los simbolos de la gramatica como **variables** (no terminales) y **terminales**.
-   **Validacion de Formato**: Asegura que la gramatica cumpla con la sintaxis basica esperada, como el formato `Variable : Produccion`.
-   **Manejo de Errores**: Proporciona mensajes de error claros si se detectan problemas de formato en la gramatica.

### `AnalizadorExtendido.java` (Analizador Sintactico LL(1))

Esta clase hereda de `Analizador` y añade la logica avanzada necesaria para el analisis sintactico. Su objetivo es transformar la gramatica para que sea apta para un parser predictivo y luego construir la tabla de analisis.

-   **Eliminacion de la Recursividad por la Izquierda**: Un paso crucial que transforma la gramatica para evitar bucles infinitos en el analizador descendente. Por ejemplo, una produccion como `A -> Aα | β` se transforma en `A -> βA'` y `A' -> αA' | e`.
-   **Calculo de los Conjuntos PRIMERO (`First`)**: Determina el conjunto de todos los terminales con los que puede iniciar una cadena derivada de cada variable.
-   **Calculo de los Conjuntos SEGUNDO (`Follow`)**: Identifica el conjunto de terminales que pueden aparecer inmediatamente despues de una variable en cualquier derivacion valida.
-   **Generación de la Tabla Predictiva LL(1)**: Utiliza los conjuntos **First** y **Follow** para construir la matriz de analisis sintactico.

---

## Flujo de Ejecucion

El proceso de uso de estas clases sigue una secuencia logica:

1.  Se carga la gramatica en una instancia de `Analizador`.
2.  `Analizador` realiza el pre-procesamiento, identificando todas las variables y terminales.
3.  Se utiliza una instancia de `AnalizadorExtendido` para aplicar los algoritmos LL(1) en el siguiente orden:
    * `eliminarRecursividadIzquierda()`
    * `calcularFirst()`
    * `calcularFollow()`
    * `generarTablaPredictiva()`

El resultado final es la tabla de analisis, que puede ser utilizada por un parser para validar cualquier cadena de entrada.

---

## Estructura de Archivos

-   `Analizador.java`: Logica del pre-procesador.
-   `AnalizadorExtendido.java`: Extiende `Analizador` con la lógica LL(1).
-   `Produccion.java`: Clase de modelo simple que representa una produccion de la gramatica (ej. `S → a b`).
-   `Ventana.java`: Interfaz grafica 