# AoC2025 — Advent of Code 2025 (Ingeniería del Software II)

Soluciones a los 12 ejercicios de [Advent of Code 2025](https://adventofcode.com/2025)
resueltos aplicando principios de Ingeniería del Software: **SOLID**, diseño orientado a
objetos, patrones de diseño cuando aportan, código limpio e inmutabilidad.

El objetivo no es solo que el problema salga, sino que la solución sea **mantenible,
extensible y defendible**: responsabilidades separadas, abstracciones e bajo acoplamiento.

## Tecnologías
- **Java 17**
- **Maven** (un módulo por día)
- **JUnit 5** (tests de aceptación sobre el ejemplo del enunciado + tests unitarios)

## Estructura

Cada día es un módulo Maven independiente con su propio `README.md` (explicación,
decisiones de diseño y preguntas de defensa):

```
AoC2025/
├── dia01/ … dia12/        un modulo Maven por dia
│   ├── README.md          explicacion + defensa del dia
│   ├── pom.xml
│   └── src/
│       ├── main/java/software/aoc/dayNN/   codigo (paquete software.aoc.dayNN)
│       │   ├── a/   logica exclusiva de la Parte 1
│       │   └── b/   logica exclusiva de la Parte 2
│       ├── main/resources/input.txt
│       └── test/java/software/aoc/dayNN/   tests JUnit 5
└── ENUNCIADOS.md          los 12 enunciados recopilados
```

Esqueleto común a todos los días: `Main` (composition root) → `Parser` → `VO` / `Model`
→ `Solver` (Context) que delega en una `Interface` (Strategy) implementada por `Part1`
(`a/`) y `Part2` (`b/`). Lo común vive en el paquete base; lo exclusivo de cada parte, en
`a/` y `b/`.

## Cómo compilar y ejecutar

Desde la carpeta de un día (por ejemplo `dia08`):

```bash
cd dia08
mvn test                                                      # ejecuta los tests
mvn -q compile exec:java -Dexec.mainClass="software.aoc.day08.Main"   # imprime el resultado
```

(`exec:java` resuelve el plugin de Maven online; con conexión a internet funciona sin más.)

## Índice

| Día | Problema | Algoritmo principal | Detalle |
|----:|----------|---------------------|---------|
| 1  | Secret Entrance     | Simulación + aritmética modular            | [README](dia01/README.md) |
| 2  | Gift Shop           | Fuerza bruta + patrón de repetición        | [README](dia02/README.md) |
| 3  | Lobby               | Greedy (selección por ventanas)            | [README](dia03/README.md) |
| 4  | Printing Department | Simulación iterativa (autómata celular)    | [README](dia04/README.md) |
| 5  | Cafeteria           | Intervalos (ordenar + fusionar)            | [README](dia05/README.md) |
| 6  | Trash Compactor     | Parsing por columnas + reduce              | [README](dia06/README.md) |
| 7  | Laboratories        | BFS (P1) / programación dinámica (P2)      | [README](dia07/README.md) |
| 8  | Playground          | Union-Find (estilo Kruskal)                | [README](dia08/README.md) |
| 9  | Movie Theater       | Fuerza bruta (P1) / barrido + sparse table (P2) | [README](dia09/README.md) |
| 10 | Factory             | Álgebra lineal (GF(2) / sistema entero exacto) | [README](dia10/README.md) |
| 11 | Reactor             | Programación dinámica sobre DAG (memoización)  | [README](dia11/README.md) |
| 12 | Christmas Tree Farm | Heurístico (condición necesaria) — solo Parte 1 | [README](dia12/README.md) |
