# Árbol B+

Práctica de implementación de un árbol B+ para el curso Estructuras de Datos.

## Funcionalidades

- Inserción de claves y datos asociados.
- Búsqueda de claves.
- Eliminación con rebalanceo automático.
- Recorrido de los siguientes `n` elementos desde una clave inicial.
- Impresión de la estructura del árbol.
- Menú de consola con validación de entradas numéricas.

## Ejecución

El proyecto requiere Java 17 o una versión posterior.

Desde la carpeta raíz:

```bash
javac -d out src/*.java
java -cp out Main
```

También puede ejecutarse directamente desde IntelliJ IDEA usando la clase `Main`.

## Clases principales

- `ArbolBMas`: contiene la raíz, el orden y las operaciones del árbol.
- `NodoArbolBMas`: representa nodos internos y hojas.
- `Main`: contiene el menú de consola y el punto de entrada del programa.

## Consideraciones

- Las claves no pueden repetirse.
- Los datos se almacenan únicamente en las hojas.
- Las hojas se mantienen enlazadas para realizar recorridos ordenados.
- La eliminación solicita préstamos o fusiona nodos cuando aparece un desbalance.
