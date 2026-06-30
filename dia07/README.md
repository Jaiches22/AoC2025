# Advent of Code 2025 - Day 7: Tachyon Manifold

Proyecto **Maven** con la solución del **Día 7**. Un haz entra por arriba en un grid con
"splitters" que lo desvían; hay que estudiar por dónde pasa.

## Qué pide el ejercicio
- **Parte 1:** seguir el haz por el grid (cada splitter lo redirige) y contar **cuántos
  splitters distintos se activan**.
- **Parte 2:** cada splitter **divide** el haz en dos, generando muchas "líneas
  temporales" (timelines). Contar el **número total de timelines** que llegan al final.

## El ejemplo paso a paso
El rayo entra por la `S` y baja; al chocar con un divisor (`^`) se detiene y nacen dos rayos (izquierda y derecha). El ejemplo:
```
.......S.......
...............
.......^.......
...............
......^.^......
...............
.....^.^.^.....
...............
....^.^...^....
...............
...^.^...^.^...
...............
..^...^.....^..
...............
.^.^.^.^.^...^.
...............
```

**Parte 1** — contar cuántas veces se **divide** el rayo:
```
21
```

**Parte 2** — en la versión cuántica cada divisor bifurca el tiempo; contar en **cuántas líneas temporales** acaba la partícula:
```
40
```

## Resultados
- Resultado real: Parte 1 = `1590`, Parte 2 = `20571740188555`.

## El algoritmo (breve)
La pieza común es **"bajar hasta el siguiente splitter"** (`findNextSplitter`): desde una
posición, avanzar hasta toparse con el próximo splitter o salir del grid.
- **Parte 1:** recorrido tipo **BFS** guardando en un `Set` los splitters ya activados; se
  cuenta el tamaño del conjunto.
- **Parte 2:** cada splitter genera dos ramas → **recursión con memoización**. El número
  de timelines desde un punto = suma de las timelines de sus ramas. Una rama que **sale del
  grid** (por el fondo o un borde) cuenta como **1 timeline**.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: llama al parser e inyecta cada estrategia.
- **`ManifoldParser`** *(Parser)*: convierte las líneas en un `TachyonManifoldModel`
  (`char[][]`). No crea `PositionVO`. Solo construye el grid.
- **`TachyonManifoldModel`** *(Modelo)*: guarda el grid y sabe localizar la fuente
  (`sourcePosition`), bajar al siguiente splitter (`findNextSplitter`) y dar las posiciones
  a izquierda/derecha de un splitter. Aquí nace el movimiento del haz (y aquí se crean los
  `PositionVO`). Las PositionVO son coordenadas derivadas de navegar ese grid, así que las crea el Model,
  que es quien tiene esa información.
- **`PositionVO`** *(Value Object)*: una posición `(fila, columna)` inmutable (`record`).
  Sabe navegar dando una posición nueva hacia abajo/izquierda/derecha (`below`, `left`,
  `right`); como es inmutable, no se mueve, genera una posición nueva. Su `equals`/`hashCode`
  de record permiten usarla como clave del memo en la Parte 2.
- **`BeamCounterInterface`** *(Strategy)*: el contrato `count(manifold)`.
- **`BeamCounterPart1`** / **`BeamCounterPart2`** *(ConcreteStrategy)*: BFS de splitters /
  timelines con memoización.
- **`TachyonSolver`** *(Context)*: pasa el modelo a la estrategia.

**Flujo:** `Main` → `ManifoldParser` produce un `TachyonManifoldModel` → `Main` crea `TachyonSolver` con una estrategia `BeamCounterInterface` (`BeamCounterPart1` o `BeamCounterPart2`) → el solver delega en la estrategia, que recorre el manifold pidiéndole el siguiente splitter. El modelo navega con `PositionVO` (sabe *moverse*); la estrategia decide *qué contar*.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: el modelo concentra el movimiento del haz; cada estrategia, una forma
  de contar.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: el solver depende de la interfaz, no de las concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común en base; reglas en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `TachyonSolver`, `findNextSplitter`, `BeamCounterPart2`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz oculta BFS vs memoización.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `ManifoldParser`, `PositionVO`, `TachyonManifoldModel`, `BeamCounterPart1`/
  `Part2`, `TachyonSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade una clase nueva; el solver intacto.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos estrategias son sustituibles vía `BeamCounterInterface`.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `BeamCounterInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `TachyonSolver` depende de la abstracción.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: `findNextSplitter` (bajar al próximo splitter) se escribe una vez en el modelo y
  lo usan las dos partes.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: no se añade nada que el problema no pida.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la estrategia; las partes no
  heredan entre sí.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: la estrategia pide al modelo el siguiente splitter, sin acceder a la
  matriz del grid.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: interfaz de un método; `PositionVO`
  inmutable (**mínima sorpresa**); el memo local mantiene la estrategia sin efectos
  secundarios.
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: la estrategia se inyecta por el constructor.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `TachyonSolver` — pasa el modelo a la estrategia.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `BeamCounterInterface` — el contrato `count(manifold)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `BeamCounterPart1` (BFS) y `BeamCounterPart2` (memoización).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class TachyonSolver { -counter: BeamCounterInterface +solve(manifold) long }
    class BeamCounterInterface { <<Interface>> +count(manifold) long }
    class BeamCounterPart1 { +count(manifold) long }
    class BeamCounterPart2 { +count(manifold) long }
    class TachyonManifoldModel { +sourcePosition() PositionVO +findNextSplitter(start) PositionVO +leftOf(splitter) PositionVO +rightOf(splitter) PositionVO }
    class PositionVO { <<Record>> +row() int +col() int +below() PositionVO +left() PositionVO +right() PositionVO }
    class ManifoldParser { +parse(lines) TachyonManifoldModel }

    Main ..> ManifoldParser : usa
    Main ..> TachyonSolver : usa
    Main ..> BeamCounterPart1 : instancia
    Main ..> BeamCounterPart2 : instancia
    TachyonSolver --> BeamCounterInterface : depende de
    BeamCounterPart1 ..|> BeamCounterInterface : implementa
    BeamCounterPart2 ..|> BeamCounterInterface : implementa
    BeamCounterPart1 ..> TachyonManifoldModel : usa
    BeamCounterPart2 ..> TachyonManifoldModel : usa
    TachyonManifoldModel --> PositionVO : usa
    ManifoldParser ..> TachyonManifoldModel : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia07/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day07/
    │   │       ├── BeamCounterInterface.java   ← común (Strategy)
    │   │       ├── PositionVO.java              ← común (Value Object)
    │   │       ├── TachyonManifoldModel.java    ← común (Modelo)
    │   │       ├── ManifoldParser.java          ← común (Parser)
    │   │       ├── TachyonSolver.java           ← común (Context/orquestador)
    │   │       ├── Main.java                     ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── BeamCounterPart1.java     ← EXCLUSIVO Parte 1 (BFS)
    │   │       └── b/
    │   │           └── BeamCounterPart2.java     ← EXCLUSIVO Parte 2 (memoización)
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day07/
                └── Day07Test.java
```
Las clases **comunes** viven en el paquete base `software.aoc.day07`; lo **exclusivo** de cada parte
en `software.aoc.day07.a` y `software.aoc.day07.b`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se usan estructuras estándar.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer..
- **Herencia entre las partes:** una usa BFS y la otra recursión memoizada → composición
  sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day07Test`:
- **Parte 1 (BFS): splitters activados = 2** — valida el conteo de splitters unicos alcanzados (los rayos se fusionan).
- **Parte 2 (timelines memoizadas) = 3** — valida el conteo de caminos completos (los caminos se bifurcan, no se fusionan).
- **Modelo: localiza la fuente y baja al siguiente splitter** — unit test de la navegación del Model: encuentra la `S` y el primer `^` debajo.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`PositionVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`TachyonManifoldModel`**: de solo lectura: guarda el grid en un campo `final` y solo lo consulta (buscar la fuente, el siguiente splitter); nunca lo modifica.
- **`ManifoldParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`TachyonSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`BeamCounterPart1`**: sin estado: calcula con variables locales.
- **`BeamCounterPart2`**: sin estado: calcula con variables locales. La memoización es un `Map` local al método, no un campo.
- **`BeamCounterInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **Memoización para no recalcular:** sin ella, la Parte 2 sería exponencial (cada splitter
  dobla las ramas). El memo guarda, por posición de inicio de haz, cuántas timelines salen
  de ahí.
- **El memo es LOCAL al cálculo, no un campo del objeto:** así la estrategia es
  **stateless** (sin estado entre ejecuciones), reutilizable y segura.
- **La rama que sale del grid = 1 timeline:** el caso base (`hasLeft ? ... : 1L`).
- **`long`:** el total de timelines llega a ~2 × 10¹³, fuera de `int`.
- **El movimiento del haz vive en `TachyonManifoldModel` y `PositionVO`:** el modelo sabe
  localizar la fuente y bajar al siguiente splitter; el `PositionVO`, al ser inmutable, sabe
  darte su celda de abajo/izquierda/derecha (`below`/`left`/`right`). Las estrategias solo
  deciden *qué* cuentan, no *cómo* se mueve el haz.
