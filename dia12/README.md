# Advent of Code 2025 - Day 12: Christmas Tree Farm

Proyecto **Maven** con la solución del **Día 12**. Cada región tiene un ancho y alto y una
lista de regalos (por forma y cantidad) que deben caber debajo del árbol.

> **Este ejercicio solo tiene Parte 1**, así que solo hay carpeta `a` (no hay `b`).

## Qué pide el ejercicio
- **Parte 1:** cada región tiene unas dimensiones y una lista de regalos (cada regalo es
  una forma en un grid de `#`). Hay que contar **cuántas regiones pueden contener todos sus
  regalos**.

## Resultados
- Resultado real: Parte 1 = `575`.

## Cómo ejecutar
Coloca tu `input.txt` (formas con cabeceras `0:`/`1:`… y regiones `WxH: c0 c1 …`) en
**`src/main/resources/`** y ejecuta:
```bash
mvn compile
mvn exec:java -Dexec.mainClass="software.aoc.day12.Main"
mvn test
```
> El input se lee como recurso del classpath. Si lo cambias, recompila (`mvn compile`).

## El algoritmo (breve)
Para cada región se suman las celdas que ocupan todos sus regalos requeridos
(`cantidad_de_la_forma × celdas_de_la_forma`) y se comprueba que esa suma **quepa en el
área** de la región (`celdas_necesarias <= ancho × alto`). Se cuentan las regiones que
cumplen.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: llama al parser e inyecta el checker.
- **`PuzzleParser`** *(Parser)*: detecta cabeceras de forma y líneas de región, cuenta las
  celdas `#` de cada forma y construye con ellas (`ShapeVO`) y las regiones (`RegionVO`) el `PuzzleInputVO`. Solo parsea, no calcula.
- **`ShapeVO`** *(Value Object)*: una forma de regalo (`index` + `cellCount`, número de
  celdas que ocupa).
- **`RegionVO`** *(Value Object)*: una región y cantidad de regalos por forma(`width`, `height`, cantidades por forma);
  sabe `area()`.
- **`PuzzleInputVO`** *(Value Object)*: agrupa las formas y las regiones para que el parser
  devuelva una sola cosa y el solver reciba un único parámetro.
- **`FeasibilityCheckerInterface`** *(Strategy)*: el contrato
  `canFitAllPresents(region, shapes)`.
- **`FeasibilityCheckerPart1`** *(ConcreteStrategy)*: el chequeo por conteo de celdas.
- **`FarmSolver`** *(Context)*: recorre las regiones y cuenta las viables.

**Flujo:** `Main` → `PuzzleParser` produce un `PuzzleInputVO` (las `ShapeVO` y las `RegionVO`) → `Main` crea `FarmSolver` con una estrategia `FeasibilityCheckerInterface` (`FeasibilityCheckerPart1`) → el solver, por cada `RegionVO`, pregunta al checker si caben todos sus regalos (comparando con las `ShapeVO`) y cuenta las que sí. El checker decide la regla de viabilidad; el solver solo cuenta.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: el parser parsea, los VO guardan datos, el checker decide viabilidad,
  el solver cuenta.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: `FarmSolver` depende de la interfaz, no del checker concreto.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común en base; el checker en `a` (no hay `b`).
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `FarmSolver`, `canFitAllPresents`, `cellCount`, `area`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz oculta el método de viabilidad.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `PuzzleParser`, los tres VO, `FeasibilityCheckerPart1`, `FarmSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: se puede añadir otra estrategia de viabilidad (empaquetado real) como clase
  nueva, sin tocar el solver.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: cualquier implementación de `FeasibilityCheckerInterface` es sustituible.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `FeasibilityCheckerInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `FarmSolver` depende de la abstracción, no de la concreta.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: el conteo de celdas (en el parser) y el cálculo de área (en `RegionVO`) están
  centralizados, sin repetirse.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: se resuelve con el conteo de celdas (basta para este input) en vez de montar
  un backtracking que no hace falta; y `ShapeVO` guarda solo el conteo, no la geometría que
  nadie usa. La limitación se documenta.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone el checker.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: el solver pregunta al checker y a `RegionVO`/`ShapeVO` por sus
  métodos, sin navegar estructuras internas.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: interfaz de un método; los VO inmutables con
  copia defensiva de las listas (**mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: el checker se inyecta en `FarmSolver` por el constructor.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `FarmSolver` — recorre las regiones y delega la viabilidad en el checker.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `FeasibilityCheckerInterface` — el contrato
  `canFitAllPresents(region, shapes)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `FeasibilityCheckerPart1` (conteo de celdas). El diseño admite otra
  (`BacktrackingFeasibilityChecker`) sin cambios en el resto.

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class FarmSolver { -checker: FeasibilityCheckerInterface +countFeasibleRegions(input) long }
    class FeasibilityCheckerInterface { <<Interface>> +canFitAllPresents(region, shapes) boolean }
    class FeasibilityCheckerPart1 { +canFitAllPresents(region, shapes) boolean }
    class PuzzleInputVO { <<Record>> +shapes() List~ShapeVO~ +regions() List~RegionVO~ }
    class ShapeVO { <<Record>> +index() int +cellCount() int }
    class RegionVO { <<Record>> +area() int +shapeCounts() List~Integer~ }
    class PuzzleParser { +parse(lines) PuzzleInputVO }

    Main ..> PuzzleParser : usa
    Main ..> FarmSolver : usa
    Main ..> FeasibilityCheckerPart1 : instancia
    FarmSolver --> FeasibilityCheckerInterface : depende de
    FeasibilityCheckerPart1 ..|> FeasibilityCheckerInterface : implementa
    FeasibilityCheckerPart1 ..> RegionVO : usa
    FeasibilityCheckerPart1 ..> ShapeVO : usa
    FarmSolver ..> PuzzleInputVO : usa
    PuzzleInputVO --> ShapeVO : contiene
    PuzzleInputVO --> RegionVO : contiene
    PuzzleParser ..> PuzzleInputVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia12/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day12/
    │   │       ├── FeasibilityCheckerInterface.java  ← común (Strategy)
    │   │       ├── ShapeVO.java                       ← común (Value Object)
    │   │       ├── RegionVO.java                      ← común (Value Object)
    │   │       ├── PuzzleInputVO.java                 ← común (Value Object)
    │   │       ├── PuzzleParser.java                  ← común (Parser)
    │   │       ├── FarmSolver.java                    ← común (Context/orquestador)
    │   │       ├── Main.java                           ← común (Composition Root)
    │   │       └── a/
    │   │           └── FeasibilityCheckerPart1.java     ← EXCLUSIVO Parte 1
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day12/
                └── Day12Test.java
```
Este ejercicio **solo tiene Parte 1**, así que solo existe la carpeta `a` (no hay `b`).
Las clases comunes viven en el paquete base `software.aoc.day12`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; con un solo checker, una fábrica
  sobra del todo (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con streams.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **`CellVO` / geometría de las formas:** descartado **a propósito**. La Parte 1 solo
  necesita cuántas celdas ocupa cada forma, no dónde; guardar la posición de cada celda
  sería un dato que nadie consulta (YAGNI). Se añadiría si se implementara el empaquetado
  real (que sí necesita la forma completa).
- **Empaquetado real con backtracking:** descartado **a propósito** para este input (el
  conteo de celdas basta y es más simple). El diseño queda preparado para añadirlo como
  otra `ConcreteStrategy` (OCP).
- **Herencia:** al haber una sola parte, no hay jerarquía que justificar; la interfaz
  permite ampliar por composición.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day12Test`:
- **El parser cuenta las celdas '#' de cada forma y lee las regiones** — unit test del parser: número de celdas por forma, area y cantidades por region.
- **Checker: viable cuando las celdas necesarias caben (7 <= 9)** — valida la condicion necesaria en el caso afirmativo.
- **Checker: inviable cuando superan el area (15 > 4)** — valida el caso negativo (la region no puede con todos los regalos).
- **El solver cuenta solo las regiones viables** — prueba el agregado del solver: filtra y cuenta las regiones que pasan el checker.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`ShapeVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`RegionVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`PuzzleInputVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`PuzzleParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`FarmSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`FeasibilityCheckerPart1`**: sin estado: calcula con variables locales.
- **`FeasibilityCheckerInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **Chequeo por conteo de celdas:** el empaquetado real (rotaciones,
  volteos, sin solapes) sería un problema NP duro; el conteo de celdas es una **cota
  necesaria** que, para este input, ya distingue las regiones viables.
- **Se modela solo lo que el algoritmo usa:** de cada forma solo interesa **cuántas celdas
  ocupa**, no dónde. Por eso el parser cuenta los `#` y `ShapeVO` guarda `cellCount`, sin
  arrastrar las coordenadas de cada celda (que la Parte 1 nunca consulta). Modelar la
  posición de cada celda sería guardar datos que no se usan (YAGNI).
- **El diseño deja la puerta abierta (OCP):** si hiciera falta el empaquetado real,
  bastaría una nueva implementación de `FeasibilityCheckerInterface` (p.ej.
  `BacktrackingFeasibilityChecker`) inyectada en `FarmSolver`, **sin tocar nada más**. Ese
  checker sí necesitaría la geometría de las formas; se añadiría entonces, no antes.
- **`long` en el conteo:** la suma de celdas podría superar `int` en regiones grandes.
