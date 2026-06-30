# Advent of Code 2025 - Day 10: Indicator Lights / Joltage Counters

Proyecto **Maven** con la solución del **Día 10**. Cada línea es una máquina con un patrón
objetivo `[..#.]`, botones `(i,j)` y, en la Parte 2, contadores objetivo `{a,b}`.

## Qué pide el ejercicio
- **Parte 1 (luces):** cada botón **invierte** (toggle) las luces de sus índices. Hay que
  encontrar el **número mínimo de botones** que pulsar para dejar las luces en el patrón
  objetivo, y sumar esos mínimos.
- **Parte 2 (joltage):** ahora cada botón **suma +1** a unos contadores. Hay que llevar
  cada contador a su valor objetivo `{a,b}` con el **mínimo de pulsaciones**, y sumar.

## El ejemplo paso a paso
Cada línea es una máquina: diagrama de luces en `[...]`, botones en `(...)` (índices que cambian) y objetivos en `{...}`. El ejemplo:
```
[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}
[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}
```

**Parte 1** — dejar las luces como el diagrama (`#`/`.`); cada botón hace *toggle*. Mínimo de pulsaciones: las máquinas necesitan 2, 3 y 2:
```
2 + 3 + 2 = 7
```

**Parte 2** — ahora los botones **suman** a contadores (uno por valor de `{...}`) hasta su objetivo. Las máquinas necesitan 10, 12 y 11:
```
10 + 12 + 11 = 33
```

## Resultados
- Resultado real: Parte 1 = `434`, Parte 2 = `15132`.

## El algoritmo (breve)
Las dos partes son **problemas matemáticos distintos** (por eso dos interfaces):
- **Parte 1 (toggle, GF(2)):** como el toggle es XOR, cada botón se pulsa 0 o 1 veces.
  Botones y patrón se representan como **bitmasks** (`long`); combinar es un XOR O(1). Se
  busca por fuerza bruta el **subconjunto más pequeño** cuyo XOR iguala el objetivo.
- **Parte 2 (joltage, entero):** los botones suman +1; cada contador objetivo es una
  ecuación. Se resuelve el **sistema lineal con fracciones exactas** y se enumeran las variables libres enteras (óptimo entero exacto, sin redondeo).

> **Cómo es exacto (sin redondeo):** se reduce la matriz `[A | objetivo]` a su forma
> escalonada reducida con **aritmética de fracciones exactas** (clase `Fraction`, sin
> decimales ni redondeo). Quedan unas pocas variables libres; se **enumeran sus valores
> enteros** dentro de su cota y, para cada combinación, se calculan las variables básicas,
> descartando las que no son enteras o son negativas. Se devuelve la suma mínima. Es el
> **óptimo entero exacto**, no una relajación. La única limitación es de rendimiento (la
> enumeración es exponencial en el número de variables libres), no de corrección; para este
> input el sistema tiene pocos grados de libertad y va sobrado.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: cablea todo: llama al parser, crea el `MachineSolver` inyectándole las dos estrategias y lanza cada parte.
- **`MachineParser`** *(Parser)*: traduce el texto a máquinas. Como cada parte interpreta la línea distinto, ofrece dos lecturas: `parseToggleMachines` (luces, Parte 1) y `parseJoltageMachines` (contadores, Parte 2). Solo parsea, no calcula.
- **`ButtonVO`** *(Value Object)*: representa un botón con la lista de índices que afecta. Precalcula una vez su `bitmask` (los índices vistos como bits) para que la Parte 1 pueda combinar botones con un XOR rápido en vez de recorrer listas. Inmutable.
- **`ToggleMachineVO`** *(Value Object)*: una máquina vista como problema de la Parte 1: el patrón de luces objetivo (qué luces deben quedar encendidas) y la lista de botones. Solo datos, inmutable.
- **`JoltageMachineVO`** *(Value Object)*: la misma máquina vista como problema de la Parte 2: los valores objetivo de los contadores y la lista de botones. Solo datos, inmutable.
- **`ToggleFinderInterface`** *(Strategy, Parte 1)*: el contrato del problema binario (encender/apagar luces); su método devuelve `int`.
- **`JoltageFinderInterface`** *(Strategy, Parte 2)*: el contrato del problema entero (incrementar contadores); su método devuelve `long`. Son dos interfaces distintas porque son dos problemas distintos (ISP).
- **`ToggleFinderPart1`** *(ConcreteStrategy)*: resuelve la Parte 1. **Algoritmo:** las luces son un sistema sobre GF(2) (cada botón hace XOR); busca el mínimo de pulsaciones probando combinaciones de botones con máscaras de bits.
- **`JoltageFinderPart2`** *(ConcreteStrategy)*: resuelve la Parte 2. **Algoritmo:** sistema lineal con incógnitas enteras; eliminación gaussiana en fracciones exactas + enumeración de las variables libres → óptimo entero exacto, sin redondeo.
- **`MachineSolver`** *(Context)*: orquesta. Recibe las máquinas ya parseadas (no parsea) y suma, para cada parte, el mínimo de pulsaciones de cada máquina, delegando en la estrategia inyectada.

**Flujo:** `Main` → `MachineParser` parsea las líneas en máquinas —`ToggleMachineVO` (con `parseToggleMachines`) y `JoltageMachineVO` (con `parseJoltageMachines`), cada una con sus `ButtonVO`— → `Main` crea `MachineSolver` inyectándole las dos estrategias, `ToggleFinderPart1` (`ToggleFinderInterface`) y `JoltageFinderPart2` (`JoltageFinderInterface`), y le pasa las máquinas ya parseadas → el solver suma, delegando en la estrategia de cada parte.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: cada estrategia resuelve un problema; el parser solo parsea; los VO
  solo guardan datos.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: `MachineSolver` depende de dos interfaces, no de las concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común (las dos interfaces incluidas) en base; implementaciones en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `ToggleFinderPart1`, `JoltageFinderPart2`, `bitmask`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: cada interfaz oculta su algoritmo.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `MachineParser`, los tres VO, `ToggleFinderPart1`, `JoltageFinderPart2`,
  `MachineSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade clases e interfaz nuevas; la Parte 1 no se toca.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: cada implementación es sustituible por su interfaz.
- **ISP (protagonista aquí)** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `ToggleFinderInterface` y `JoltageFinderInterface` están
  **separadas** porque modelan problemas distintos (binario vs entero); una sola interfaz
  obligaría a métodos irrelevantes.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `MachineSolver` depende de las dos abstracciones.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: `ButtonVO` (con su bitmask) y el parseo de botones se comparten entre las dos
  partes.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: la Parte 2 se resuelve con un sistema lineal de fracciones exactas y enumeracion de las variables libres (basta), sin arrastrar un  solver ILP pesado; la limitación se documenta.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone las dos estrategias.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: el solver habla con las interfaces y los VO por sus métodos.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: interfaces de un método; `JoltageMachineVO`
  con copia defensiva → inmutabilidad real y **mínima sorpresa**.
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: las dos estrategias se inyectan en `MachineSolver`.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (dos, roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `MachineSolver` — recorre las máquinas y delega en las dos estrategias.
- **Strategy (interfaces)** *(el contrato común de las estrategias intercambiables)*: `ToggleFinderInterface` (Parte 1) y `JoltageFinderInterface`
  (Parte 2).
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `ToggleFinderPart1` (GF(2)) y `JoltageFinderPart2` (sistema lineal).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class MachineSolver {
        -toggleFinder: ToggleFinderInterface
        -joltageFinder: JoltageFinderInterface
        +solveToggle(toggleMachines) long
        +solveJoltage(joltageMachines) long
    }
    class ToggleFinderInterface { <<Interface>> +solve(machine) int }
    class JoltageFinderInterface { <<Interface>> +solve(machine) long }
    class ToggleFinderPart1 { +solve(machine) int }
    class JoltageFinderPart2 { +solve(machine) long }
    class ButtonVO { +bitmask() long }
    class ToggleMachineVO { +targetMask() long }
    class JoltageMachineVO { +joltages() int[] }
    class MachineParser { +parseToggleMachines(lines) List~ToggleMachineVO~ +parseJoltageMachines(lines) List~JoltageMachineVO~ }

    Main ..> MachineSolver : usa
    Main ..> ToggleFinderPart1 : instancia
    Main ..> JoltageFinderPart2 : instancia
    MachineSolver --> ToggleFinderInterface : depende de
    MachineSolver --> JoltageFinderInterface : depende de
    Main --> MachineParser : usa
    ToggleFinderPart1 ..|> ToggleFinderInterface : implementa
    JoltageFinderPart2 ..|> JoltageFinderInterface : implementa
    ToggleFinderPart1 ..> ToggleMachineVO : usa
    JoltageFinderPart2 ..> JoltageMachineVO : usa
    MachineParser ..> ToggleMachineVO : crea
    MachineParser ..> JoltageMachineVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia10/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day10/
    │   │       ├── ToggleFinderInterface.java    ← común (Strategy Parte 1)
    │   │       ├── JoltageFinderInterface.java    ← común (Strategy Parte 2)
    │   │       ├── ButtonVO.java                  ← común (Value Object)
    │   │       ├── ToggleMachineVO.java           ← común (Value Object)
    │   │       ├── JoltageMachineVO.java          ← común (Value Object)
    │   │       ├── MachineParser.java             ← común (Parser)
    │   │       ├── MachineSolver.java             ← común (Context/orquestador)
    │   │       ├── Main.java                       ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── ToggleFinderPart1.java      ← EXCLUSIVO Parte 1 (GF(2))
    │   │       └── b/
    │   │           └── JoltageFinderPart2.java     ← EXCLUSIVO Parte 2 (sistema lineal)
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day10/
                └── Day10Test.java
```
Las clases **comunes** (incluidas las dos interfaces) viven en `software.aoc.day10`; lo **exclusivo** de
cada parte en `software.aoc.day10.a` y `software.aoc.day10.b`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con streams.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las partes:** son dos algoritmos distintos → composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day10Test`:
- **Parte 1: mínimo de pulsaciones para las luces (ejemplo = 7)** — valida el agregado de la Parte 1 (XOR sobre GF(2)).
- **Parte 2: mínimo de pulsaciones para el joltage (ejemplo = 33)** — valida el agregado de la Parte 2 (sistema lineal entero exacto).
- **Parte 2: cada máquina al óptimo entero (10, 12, 11)** — prueba el solver lineal máquina a máquina, no solo la suma final.
- **`ButtonVO` precalcula su bitmask (0,2,3 -> 0b1101)** — unit test del VO: la máscara de bits que usa el XOR de la Parte 1.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`ButtonVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`ToggleMachineVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`JoltageMachineVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`MachineParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`MachineSolver`**: sin estado mutable: solo guarda dos referencias `final` a las estrategias inyectadas; no calcula sobre estado propio.
- **`ToggleFinderPart1`**: sin estado: calcula con variables locales.
- **`JoltageFinderPart2`**: sin estado: calcula con variables locales.
- **`ToggleFinderInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`JoltageFinderInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **Bitmask + XOR en la Parte 1:** "pulsar un botón" es un XOR en O(1); muy eficiente.
- **Fuerza bruta por tamaños crecientes:** se prueban subconjuntos de 0, 1, 2... botones y
  se devuelve el primero que funciona → garantiza el **mínimo**.
- **Dos interfaces separadas (ISP):** toggle y joltage son problemas distintos; no se
  fuerza a una sola interfaz a cubrir ambos.
- **Copia defensiva del array de joltages:** `JoltageMachineVO` clona el `int[]` (los
  arrays son mutables) para ser un VO inmutable de verdad.
