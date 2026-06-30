# Advent of Code 2025 - Day 4: Printing Department

Proyecto **Maven** con la solución del **Día 4**. Hay un grid de rollos de papel (`@`);
un rollo es **accesible** si tiene menos de 4 vecinos (en las 8 direcciones).

## Qué pide el ejercicio
- **Parte 1:** contar **cuántos rollos son accesibles** (tienen menos de 4 vecinos
  ocupados a su alrededor, contando las 8 direcciones).
- **Parte 2:** retirar los rollos por **rondas**: en cada ronda se quitan a la vez todos
  los accesibles, y esto cambia quién es accesible en la siguiente ronda. Contar el
  **total de rollos retirados** hasta que no quede ninguno.

## El ejemplo paso a paso
El input es una rejilla con rollos (`@`) y huecos (`.`). El ejemplo:
```
..@@.@@@@.
@@@.@.@.@@
@@@@@.@.@@
@.@@@@..@.
@@.@@@@.@@
.@@@@@@@.@
.@.@.@.@@@
@.@@@.@@@@
.@@@@@@@@.
@.@.@@@.@.
```
Un montacargas puede coger un rollo si tiene **menos de cuatro** rollos en sus 8 casillas vecinas.

**Parte 1** — contar los rollos accesibles de entrada:
```
13
```

**Parte 2** — retirar los accesibles por rondas (al quitarlos, otros se vuelven accesibles) hasta que no quede ninguno. Se retiran en rondas de 13, 12, 7, 5, 2, 1, 1, 1, 1; en total:
```
43
```

## Resultados
- Ejemplo del enunciado: Parte 1 = `13`, Parte 2 = `43`.
- Resultado real: Parte 1 = `1451`, Parte 2 = `8701`.

## El algoritmo (breve)
Un rollo es accesible si tiene **menos de 4 vecinos** ocupados (8 direcciones:
ortogonales + diagonales).
- **Parte 1:** recorre el grid y cuenta las celdas `@` accesibles.
- **Parte 2:** por **rondas**. En cada ronda se calculan **todos** los accesibles, se
  retiran **simultáneamente** y se recalcula sobre el grid resultante. Se repite hasta
  que una ronda no retira nada. Resultado = suma de retirados en todas las rondas.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: parsea el grid (uno nuevo para la Parte 2) e inyecta
  cada estrategia.
- **`GridParser`** *(Parser)*: recorre las líneas y crea un `CellVO` por cada rollo (`@`),
  con los que construye el `PaperGridModel`. Solo parsea, no calcula.
- **`CellVO`** *(Value Object)*: una coordenada `(fila, columna)` inmutable (`record`). Es
  la identidad de cada rollo (su `equals`/`hashCode` permiten usarla como clave de un `Set`)
  y conoce sus **8 vecinos** (`neighbors()`).
- **`PaperGridModel`** *(Modelo)*: guarda el grid como un `Set<CellVO>` y sabe decir si una
  celda es accesible, listar las accesibles (`accessibleCells`) y retirar celdas (`remove`).
  Aquí vive toda la lógica del grid.
- **`RollCounterInterface`** *(Strategy)*: el contrato `count(grid)`.
- **`RollCounterPart1`** / **`RollCounterPart2`** *(ConcreteStrategy)*: contar accesibles /
  retirar por rondas y sumar.
- **`PrintingDepartmentSolver`** *(Context)*: pasa el grid a la estrategia y devuelve el
  resultado.

**Flujo:** `Main` → `GridParser` produce un `PaperGridModel` formado por `CellVO` → `Main` crea `PrintingDepartmentSolver` con una estrategia `RollCounterInterface` (`RollCounterPart1` o `RollCounterPart2`) → el solver delega en la estrategia, que opera sobre el modelo. El `PaperGridModel` resuelve la accesibilidad (cada `CellVO` conoce sus 8 vecinos) y la estrategia decide *qué* hacer con los accesibles.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: el modelo concentra la lógica del grid; el parser solo parsea; cada
  estrategia, una regla.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: el solver depende de la interfaz, no de las concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común en base; reglas en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `PrintingDepartmentSolver`, `accessibleCells`, `RollCounterPart2`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz oculta cómo se cuenta o se retira.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `GridParser`, `CellVO`, `PaperGridModel`, `RollCounterPart1`/`Part2`,
  `PrintingDepartmentSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade una clase nueva; el solver no se toca.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos estrategias son sustituibles vía `RollCounterInterface`.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `RollCounterInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: el solver depende de la abstracción.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: la vecindad vive una sola vez en `CellVO.neighbors()` y la accesibilidad/retirada en `PaperGridModel`; las dos estrategias lo reutilizan sin duplicar nada.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: no se monta nada que el problema no pida.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la estrategia; las partes no
  heredan entre sí.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: la estrategia pide al modelo `accessibleCells()` y `remove(...)`, sin acceder al conjunto interno.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: la interfaz expone solo `count`; `CellVO` es
  inmutable (**mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: la estrategia se inyecta por el constructor.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `PrintingDepartmentSolver` — recibe la estrategia y le pasa el grid.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `RollCounterInterface` — el contrato `count(grid)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `RollCounterPart1` (cuenta accesibles) y `RollCounterPart2` (retira
  por rondas y suma).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class PrintingDepartmentSolver { -counter: RollCounterInterface +solve(grid) long }
    class RollCounterInterface { <<Interface>> +count(grid) long }
    class RollCounterPart1 { +count(grid) long }
    class RollCounterPart2 { +count(grid) long }
    class PaperGridModel { +accessibleCells() List~CellVO~ +remove(cell) void +isEmpty() boolean }
    class CellVO { <<Record>> +row() int +col() int +neighbors() List~CellVO~ }
    class GridParser { +parse(lines) PaperGridModel }

    Main ..> GridParser : usa
    Main ..> PrintingDepartmentSolver : usa
    Main ..> RollCounterPart1 : instancia
    Main ..> RollCounterPart2 : instancia
    PrintingDepartmentSolver --> RollCounterInterface : depende de
    RollCounterPart1 ..|> RollCounterInterface : implementa
    RollCounterPart2 ..|> RollCounterInterface : implementa
    RollCounterPart1 ..> PaperGridModel : usa
    RollCounterPart2 ..> PaperGridModel : usa
    PaperGridModel --> CellVO : usa
    GridParser ..> PaperGridModel : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia04/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day04/
    │   │       ├── RollCounterInterface.java     ← común (Strategy)
    │   │       ├── CellVO.java                    ← común (Value Object)
    │   │       ├── PaperGridModel.java            ← común (Modelo)
    │   │       ├── GridParser.java                ← común (Parser)
    │   │       ├── PrintingDepartmentSolver.java  ← común (Context/orquestador)
    │   │       ├── Main.java                       ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── RollCounterPart1.java       ← EXCLUSIVO Parte 1
    │   │       └── b/
    │   │           └── RollCounterPart2.java       ← EXCLUSIVO Parte 2
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day04/
                └── Day04Test.java
```
Las clases **comunes** viven en el paquete base `software.aoc.day04`; lo **exclusivo** de cada parte
en `software.aoc.day04.a` y `software.aoc.day04.b`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new` (Composition Root); sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; el grid se recorre con bucles/streams.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: podría parecer encajar ("avisar a los vecinos al retirar un rollo"), pero
  se descarta a propósito: rompería la **retirada simultánea** que exige el enunciado.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las partes:** `Part2` no hereda de `Part1` (contar vs retirar) →
  composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day04Test`:
- **Parte 1: en un 3x3 solo las 4 esquinas son accesibles** — prueba la regla '<4 vecinos' con un caso pequeno razonado (esquina=3 vecinos, lado=5, centro=8).
- **Parte 2: el 3x3 se vacia por rondas (4+4+1 = 9)** — prueba la eliminacion iterativa simultanea hasta vaciar.
- **Parte 2: una cruz se retira en varias rondas (= 5)** — caso con mas de una ronda donde el centro queda para el final.
- **Una esquina nunca llega a 4 vecinos (2x2 -> 4 accesibles)** — prueba el manejo del borde: una celda fuera del grid no esta en el conjunto, asi que cuenta como vacia sin comprobar límites.
- **`CellVO` conoce sus 8 vecinos, incluidas diagonales** — unit test del VO: la vecindad de 8 es la base del calculo de accesibilidad.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`CellVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`GridParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`PrintingDepartmentSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`RollCounterPart1`**: sin estado: calcula con variables locales.
- **`RollCounterPart2`**: sin estado: calcula con variables locales.
- **`RollCounterInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables (a proposito)**
- **`PaperGridModel`**: muta: `remove(cell)` va quitando rollos del conjunto ronda a ronda. Mutable a proposito: el problema consiste justamente en que el estado del grid evolucione.
## Detalles del código a destacar
- **Eliminación SIMULTÁNEA, no en cascada:** en la Parte 2, primero se calcula el
  conjunto completo de accesibles de la ronda (`accessibleCells()`) y **luego** se
  retiran todos. Si se retirara uno a uno recalculando al vuelo, el resultado cambiaría.
  Es el punto más importante para defender.
- **La Parte 2 parte de un grid NUEVO:** como la Parte 2 **muta** el grid (va retirando
  rollos), `Main` parsea un grid recién creado para ella, de modo que la Parte 1 (que solo
  lee) no se vea afectada. Evita un bug clásico de estado compartido.
- **El grid es un `Set<CellVO>` de celdas ocupadas**, no una matriz: cada rollo es un
  `CellVO` (la igualdad la da el `record`), así que `contains`/`remove` son O(1) y el modelo
  razona sobre celdas, no sobre índices de un array.
- **La vecindad la sabe el propio `CellVO`** (`neighbors()` devuelve sus 8 colindantes); el
  modelo solo filtra cuáles están ocupadas. Las estrategias no repiten esa lógica.
- **Rollo en esquina o borde:** lo que cae fuera del tablero no está en el conjunto, así que
  cuenta como vacío. No es un caso especial: las celdas del borde tienen menos vecinos
  posibles (una esquina, como mucho 3), por lo que un rollo en esquina nunca llega a 4
  vecinos y siempre es accesible. Sale solo, sin comprobar límites.
