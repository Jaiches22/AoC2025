# Advent of Code 2025 - Day 2: Gift Shop

Proyecto **Maven** con la solución del **Día 2**. Hay rangos de IDs separados por comas;
un ID es **inválido** si su secuencia de dígitos es una repetición. Hay que **sumar
todos los IDs inválidos** de los rangos.

## Qué pide el ejercicio
- **Parte 1:** sumar los IDs inválidos, donde inválido = el número es una secuencia
  repetida **exactamente dos veces** (p.ej. `55`, `6464`, `123123`).
- **Parte 2:** lo mismo, pero ahora inválido = una secuencia repetida **al menos dos
  veces** (p.ej. `111`, `123123123`, `1212121212`, `1111111`).

## El ejemplo paso a paso
El input es una única línea con rangos de IDs separados por comas; cada rango da su primer y último ID con `-`. El ejemplo (aquí partido por legibilidad; en el input real va en una sola línea):
```
11-22,95-115,998-1012,1188511880-1188511890,222220-222224,
1698522-1698528,446443-446449,38593856-38593862,565653-565659,
824824821-824824827,2121212118-2121212124
```

**Parte 1** — sumar los IDs **inválidos**: los que son una secuencia repetida **exactamente dos veces** (`55`, `6464`, `123123`). Por ejemplo `11-22` aporta `11` y `22`; `95-115` aporta `99`; `222220-222224` aporta `222222`. La suma de todos:
```
1227775554
```

**Parte 2** — ahora vale repetida **dos o más veces** (`123123123`, `1212121212`, `1111111`). Aparecen más: `95-115` añade `111`, `565653-565659` añade `565656`, `824824821-824824827` añade `824824824`... La suma:
```
4174379265
```

## Resultados
- Ejemplo del enunciado (`11-22,95-115,998-1012`): Parte 1 = `1142`, Parte 2 = `2252`.
- Resultado real: Parte 1 = `38437576669`, Parte 2 = `49046150754`.

## El algoritmo (breve)
Por cada rango se generan todos sus IDs, se filtran los inválidos y se suman.
- **Parte 1:** un número es inválido si su texto se parte en **dos mitades iguales**
  (longitud par y primera mitad = segunda).
- **Parte 2:** se prueba cada **período** `p` divisor de la longitud (hasta la mitad);
  si la unidad de `p` dígitos, repetida `len/p` veces, reconstruye el número, es
  inválido. La Parte 1 es el caso particular de período = mitad.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: lee el input, llama al parser y ejecuta el solver con
  cada estrategia.
- **`RangeParser`** *(Parser)*: parte la línea por comas y por `-` para construir la lista de `IdRangeVO`. Solo parsea, no calcula.
- **`IdRangeVO`** *(Value Object)*: un rango inmutable (`start`, `end`).
- **`IdCheckerInterface`** *(Strategy)*: el contrato `isInvalid(long)`.
- **`IdCheckerPart1`** / **`IdCheckerPart2`** *(ConcreteStrategy)*: la regla de "inválido"
  de cada parte (dos mitades / período divisor).
- **`InvalidIdSolver`** *(Context)*: por cada rango genera sus IDs, los filtra con la
  estrategia y suma.

**Flujo:** `Main` → `RangeParser` produce `List<IdRangeVO>` → `Main` crea `InvalidIdSolver` inyectándole una estrategia `IdCheckerInterface` (`IdCheckerPart1` o `IdCheckerPart2`) → el solver expande cada rango, filtra con `isInvalid` y suma. El solver no sabe *qué* hace inválido a un ID; eso lo decide la estrategia.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: el parser solo parsea, el VO solo guarda el rango, cada checker solo
  decide validez, el solver solo orquesta.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: `InvalidIdSolver` depende de `IdCheckerInterface`, no de las
  clases concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: lo común en el paquete base; cada regla en su subpaquete `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `InvalidIdSolver`, `IdCheckerPart2`, `isInvalid` se explican solos.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz expone *qué* (¿es inválido?) y oculta *cómo*.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `RangeParser`, `IdRangeVO`, `IdCheckerPart1`/`Part2`, `InvalidIdSolver`: una
  responsabilidad cada uno.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade una clase nueva (`IdCheckerPart2`); el solver no se toca.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos estrategias son sustituibles vía `IdCheckerInterface`.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `IdCheckerInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `InvalidIdSolver` depende de la abstracción, no de las concretas.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: la lógica de generar IDs y sumar está una sola vez en el solver; y la Parte 2
  **generaliza** la Parte 1 (período divisor) en lugar de copiar su código.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: no se añaden estructuras de datos ni abstracciones que el problema no pide.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la estrategia; las dos partes no
  heredan entre sí.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: el solver solo habla con la interfaz y con los `IdRangeVO`, no con
  detalles internos de nadie.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: `IdCheckerInterface` expone solo
  `isInvalid`; `IdRangeVO` es inmutable → comportamiento predecible (**mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: el checker se inyecta por el constructor del Context.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`, sin configuración extra.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `InvalidIdSolver` — genera los IDs de cada rango, filtra con la estrategia y
  suma.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `IdCheckerInterface` — el contrato `isInvalid(long)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `IdCheckerPart1` (dos mitades iguales) e `IdCheckerPart2` (período
  divisor).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class InvalidIdSolver { -checker: IdCheckerInterface +solve(ranges) long }
    class IdCheckerInterface { <<Interface>> +isInvalid(n) boolean }
    class IdCheckerPart1 { +isInvalid(n) boolean }
    class IdCheckerPart2 { +isInvalid(n) boolean }
    class IdRangeVO { <<Record>> +start() long +end() long }
    class RangeParser { +parse(lines) List~IdRangeVO~ }

    Main ..> RangeParser : usa
    Main ..> InvalidIdSolver : usa
    Main ..> IdCheckerPart1 : instancia
    Main ..> IdCheckerPart2 : instancia
    InvalidIdSolver --> IdCheckerInterface : depende de
    IdCheckerPart1 ..|> IdCheckerInterface : implementa
    IdCheckerPart2 ..|> IdCheckerInterface : implementa
    RangeParser ..> IdRangeVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia02/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day02/
    │   │       ├── IdCheckerInterface.java   ← común (Strategy)
    │   │       ├── IdRangeVO.java             ← común (Value Object)
    │   │       ├── RangeParser.java           ← común (Parser)
    │   │       ├── InvalidIdSolver.java       ← común (Context/orquestador)
    │   │       ├── Main.java                  ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── IdCheckerPart1.java     ← EXCLUSIVO Parte 1
    │   │       └── b/
    │   │           └── IdCheckerPart2.java     ← EXCLUSIVO Parte 2
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day02/
                └── Day02Test.java
```
Las clases **comunes** viven en el paquete base `software.aoc.day02`; lo **exclusivo** de cada parte
en `software.aoc.day02.a` (Parte 1) y `software.aoc.day02.b` (Parte 2).

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` (Composition Root) cablea con `new`; con dos
  estrategias una fábrica sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único que justificarlo (añade estado global oculto).
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con `LongStream`/streams, que ya
  usan el `Iterator` de Java.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa con interfaz incompatible que envolver.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente sobre un objeto.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay relación uno-a-muchos con notificación de cambios.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encapsular para encolar/deshacer.
- **Herencia entre las partes** y **flag `boolean modoParte2`:** descartados; ambos darían
  dos razones de cambio a una clase (viola SRP). Dos clases con la interfaz común es más
  limpio (OCP) → composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day02Test`:
- **Parte 1 sobre el ejemplo (= 1142)** — valida la suma de invalidos con la regla de la Parte 1.
- **Parte 2 sobre el ejemplo (= 2252)** — valida la suma con la regla ampliada de la Parte 2.
- **Regla Parte 1: 6464 invalido, 1234 no** — prueba directamente el criterio 'dos mitades iguales', aislado del resto.
- **Regla Parte 2: 1111111 invalido (periodo 1), 1234 no** — prueba el criterio 'un periodo divisor de la longitud repetido >=2 veces'.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`IdRangeVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`RangeParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`InvalidIdSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`IdCheckerPart1`**: sin estado: calcula con variables locales.
- **`IdCheckerPart2`**: sin estado: calcula con variables locales.
- **`IdCheckerInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **Recorrido funcional con Streams:** `flatMapToLong` "aplana" cada rango en su
  secuencia de IDs (`LongStream.rangeClosed`) y une todos los rangos en un único stream
  para `filter` + `sum`.
- **`long` y `LongStream`, no `int`:** los IDs y, sobre todo, la suma superan los ~2.100
  millones de `int` (los resultados reales pasan de 1.000 millones). Con `int` habría
  **overflow silencioso** (sin error, resultado incorrecto).
- **Parte 2 generaliza la Parte 1:** en vez de duplicar lógica, se prueba cualquier
  período divisor; por eso `1111111` (impar, período 1) es inválido en la Parte 2 y la
  Parte 1 lo perdería.
