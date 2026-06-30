# Advent of Code 2025 - Day 5: Cafetería (rangos de frescura)

Proyecto **Maven** con la solución del **Día 5**. El input tiene una lista de IDs
disponibles y una lista de rangos de frescura; hay que cruzar ambas.

## Qué pide el ejercicio
- **Parte 1:** contar **cuántos IDs disponibles** caen dentro de **algún** rango de
  frescura.
- **Parte 2:** contar **cuántos IDs distintos** cubren los rangos en total (el tamaño de
  la unión de todos los rangos, fusionando los que se solapan o son adyacentes).

## El ejemplo paso a paso
El input tiene dos partes separadas por una línea en blanco: arriba, rangos de IDs **frescos** (inclusivos, `3-5` = 3, 4 y 5); abajo, IDs disponibles. El ejemplo:
```
3-5
10-14
16-20
12-18

1
5
8
11
17
32
```

**Parte 1** — contar cuántos **disponibles** son frescos: `1` no, `5` sí (`3-5`), `8` no, `11` sí (`10-14`), `17` sí (`16-20` y `12-18`), `32` no:
```
3
```

**Parte 2** — ignorar los disponibles y contar el **total** de IDs frescos (la unión de rangos). Cubren `3,4,5` y `10,11,...,20` (los tres últimos rangos se fusionan en `10-20`):
```
14
```

## Resultados
- Ejemplo del enunciado: Parte 1 = `3`, Parte 2 = `14`.
- Resultado real: Parte 1 = `758`, Parte 2 = `343143696885053`.

## El algoritmo (breve)
- **Parte 1:** por cada ID disponible, comprueba si **algún** rango lo contiene
  (`anyMatch`) y los cuenta.
- **Parte 2:** **fusión de intervalos** (merge intervals). Se ordenan los rangos por
  inicio y se fusionan mientras el siguiente empiece antes o justo después del final del
  anterior (`start <= last.end + 1`, el `+1` por adyacencia). Se suman los tamaños de los
  intervalos fusionados.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: llama al parser e inyecta cada estrategia.
- **`RangeParser`** *(Parser)*: separa los IDs de los rangos por la línea en blanco (`indexOf("")`), crea un `RangeVO` por cada rango, recoge los IDs disponibles y los agrupa todo en un `PuzzleInputVO`. Solo parsea, no calcula.
- **`RangeVO`** *(Value Object)*: un rango inmutable con `contains(id)` y `size()`; valida
  `start <= end` en su constructor.
- **`PuzzleInputVO`** *(Value Object)*: agrupa la lista de IDs disponibles y la lista de
  rangos.
- **`FreshnessCounterInterface`** *(Strategy)*: el contrato `count(input)`.
- **`FreshnessCounterPart1`** / **`FreshnessCounterPart2`** *(ConcreteStrategy)*: cuenta los IDs en
  algún rango / calcula el tamaño de la unión por merge intervals.
- **`CafeteriaSolver`** *(Context)*: pasa el input parseado a la estrategia.

**Flujo:** `Main` → `RangeParser` produce los `RangeVO` y los agrupa en un `PuzzleInputVO` → `Main` crea `CafeteriaSolver` con una estrategia `FreshnessCounterInterface` (`FreshnessCounterPart1` o `FreshnessCounterPart2`) → el solver delega en la estrategia. Los `RangeVO` aportan `contains`/`size`; la estrategia decide cómo combinarlos.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: `RangeVO` concentra el comportamiento de un rango; el parser solo
  separa IDs y rangos; cada estrategia, una regla.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: el solver depende de la interfaz, no de las concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común en base; reglas en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `CafeteriaSolver`, `FreshnessCounterPart2`, `contains`, `size`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz oculta el método de conteo.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `RangeParser`, `RangeVO`/`PuzzleInputVO`, `FreshnessCounterPart1`/`Part2`,
  `CafeteriaSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade una clase nueva; el solver intacto.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos estrategias son sustituibles vía la interfaz.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `FreshnessCounterInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `CafeteriaSolver` depende de la abstracción.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: la lógica de un rango (`contains`, `size`) está una vez en `RangeVO`; las dos
  partes la reutilizan.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: no se materializan los IDs (no se construye un `Set` gigante); solo lo
  necesario.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la estrategia.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: el solver y las estrategias hablan con `PuzzleInputVO`/`RangeVO`
  mediante sus métodos, no con sus campos internos.
- **Diseño por contrato** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: `RangeVO` **valida su invariante** (`start <= end`) en el
  constructor → contrato explícito y comportamiento predecible (**mínima sorpresa**);
  **mínimo compromiso** en la interfaz (un método).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: la estrategia se inyecta por el constructor.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `CafeteriaSolver` — pasa el input a la estrategia.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `FreshnessCounterInterface` — el contrato `count(input)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `FreshnessCounterPart1` (IDs en algún rango) y `Part2` (tamaño de
  la unión).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class CafeteriaSolver { -counter: FreshnessCounterInterface +solve(input) long }
    class FreshnessCounterInterface { <<Interface>> +count(input) long }
    class FreshnessCounterPart1 { +count(input) long }
    class FreshnessCounterPart2 { +count(input) long }
    class RangeVO { <<Record>> +contains(id) boolean +size() long }
    class PuzzleInputVO { <<Record>> +availableIds() List~Long~ +ranges() List~RangeVO~ }
    class RangeParser { +parse(lines) PuzzleInputVO }

    Main ..> RangeParser : usa
    Main ..> CafeteriaSolver : usa
    Main ..> FreshnessCounterPart1 : instancia
    Main ..> FreshnessCounterPart2 : instancia
    CafeteriaSolver --> FreshnessCounterInterface : depende de
    FreshnessCounterPart1 ..|> FreshnessCounterInterface : implementa
    FreshnessCounterPart2 ..|> FreshnessCounterInterface : implementa
    FreshnessCounterPart1 ..> PuzzleInputVO : usa
    FreshnessCounterPart2 ..> PuzzleInputVO : usa
    PuzzleInputVO --> RangeVO : contiene
    RangeParser ..> PuzzleInputVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia05/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day05/
    │   │       ├── FreshnessCounterInterface.java  ← común (Strategy)
    │   │       ├── RangeVO.java                     ← común (Value Object)
    │   │       ├── PuzzleInputVO.java               ← común (Value Object)
    │   │       ├── RangeParser.java                 ← común (Parser)
    │   │       ├── CafeteriaSolver.java             ← común (Context/orquestador)
    │   │       ├── Main.java                         ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── FreshnessCounterPart1.java    ← EXCLUSIVO Parte 1
    │   │       └── b/
    │   │           └── FreshnessCounterPart2.java    ← EXCLUSIVO Parte 2
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day05/
                └── Day05Test.java
```
Las clases **comunes** viven en el paquete base `software.aoc.day05`; lo **exclusivo** de cada parte
en `software.aoc.day05.a` y `software.aoc.day05.b`. (Aquí no hay clase Modelo: basta con los Value Objects.)

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con streams.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las partes:** no hay relación "es-un" → composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day05Test`:
- **Parte 1 sobre el ejemplo (= 3 frescos)** — valida el conteo de IDs disponibles que caen en algun rango.
- **Parte 2 sobre el ejemplo (= 14 IDs en la union)** — valida el tamano de la union de rangos.
- **`RangeVO`: contains y size** — unit test del VO con límites inclusivos (10 y 14 dentro, 15 fuera; size = 5).
- **Parte 2: rangos adyacentes se fusionan (1-3 y 4-6 -> 6)** — caso límite: no solapan pero se tocan; comprueba que la fusión los une en uno.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`RangeVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`PuzzleInputVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`RangeParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`CafeteriaSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`FreshnessCounterPart1`**: sin estado: calcula con variables locales.
- **`FreshnessCounterPart2`**: sin estado: calcula con variables locales.
- **`FreshnessCounterInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **NO se expanden los IDs:** los rangos reales llegan a ~3,4 × 10¹⁴ valores; generarlos
  reventaría la memoria. La Parte 2 trabaja **solo con los extremos** de los intervalos
  (merge intervals). Es la decisión clave del ejercicio.
- **El `+1` de la adyacencia:** `1-5` y `6-9` no se solapan pero son **contiguos**; la
  condición `start <= last.end + 1` los fusiona para no contar un hueco inexistente.
- **`long` obligatorio:** los extremos y el tamaño de la unión superan `int` con mucho.
- **Validación en el constructor compacto del `record`:** `RangeVO` valida `start <= end`
  al construirse, así que cualquier rango del sistema es válido por definición.
