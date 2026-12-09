# Proyecto Arquitectura - Computador Hack con Multiprocesamiento

Modificación del computador Hack para soportar dos CPUs con instrucciones de control `START`, `PAUSE` y `STOP`.

## Estructura del proyecto

```
Proyecto-Arquitectura/
├── src/                  # Código fuente Java
│   ├── CPU.java
│   ├── Computador.java
│   ├── Desensamblador.java
│   ├── Instruccion.java
│   ├── Main.java
│   ├── MainPruebas.java
│   ├── Memoria.java
│   ├── TablaSimbolos.java
│   └── TraduccionASM.java
└── Archivos/             # Programas de prueba
    ├── prog1_suma.asm / .hack
    ├── prog2_mult.asm / .hack
    ├── prog3_pause.asm / .hack
    ├── prog4_comunicacion.asm / .hack
    ├── prog5_start_ya_ejecutando.asm / .hack
    └── prog6_stop.asm / .hack
```

## Requisitos

- Java JDK 8 o superior

## Cómo compilar

Desde la raíz del proyecto:

```bash
javac src/*.java
```

## Cómo ejecutar

### 1. Ensamblar los programas (generar los .hack)

```bash
java -cp src Main
```

Esto genera/actualiza los archivos `.hack` a partir de los `.asm` que están en la carpeta `Archivos/`.

### 2. Ejecutar las pruebas integradas

```bash
java -cp src MainPruebas
```

Este programa carga los `.hack`, ejecuta la máquina virtual con los 6 casos de prueba y muestra los resultados:

1. Suma paralela
2. Multiplicación paralela
3. PAUSE + reanudación
4. Comunicación por memoria compartida
5. START sobre CPU ya en ejecución
6. Demostración de STOP

## Notas

- Los programas de prueba asumen que los archivos `.hack` están en la carpeta `Archivos/`.
- La máquina virtual inicia con CPU0 en estado EJECUTANDO y CPU1 en estado DETENIDA.
- Las instrucciones de control usan el prefijo binario `101`.
