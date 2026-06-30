# Advent of Code 2025 - Day 1: Entrada Secreta

Proyecto **Maven** con la solución del **Día 1**. Una caja fuerte tiene un **dial
circular del 0 al 99** que empieza en el 50; se aplican rotaciones (`L<n>` izquierda,
`R<n>` derecha) y hay que contar apariciones del 0.

## Qué pide el ejercicio
- **Parte 1:** aplicar la lista de rotaciones al dial (que empieza en 50) y contar
  **cuántas rotaciones terminan exactamente en el 0**.
- **Parte 2:** contar **cuántas veces el dial pasa por el 0** durante todo el recorrido,
  no solo al final de cada rotación (una rotación larga puede cruzar el 0 varias veces).

## El ejemplo paso a paso
El input es una rotación por línea: `L` mueve a la izquierda (números menores) y `R` a la derecha (mayores); el dial empieza en **50** y es circular (a la izquierda del 0 está el 99). El ejemplo oficial:
```
L68
L30
R48
L5
R60
L55
L1
L99
R14
L82
```

**Parte 1** — contar cuántas rotaciones **terminan** en 0. Aplicándolas:
```
L68 -> 82
L30 -> 52
R48 -> 0     (termina en 0)
L5  -> 95
R60 -> 55
L55 -> 0     (termina en 0)
L1  -> 99
L99 -> 0     (termina en 0)
R14 -> 14
L82 -> 32
```
Termina en 0 tres veces:
```
3
```

**Parte 2** — contar **todas** las veces que el dial pasa por el 0, también *durante* una rotación. Además de esas 3, lo cruza otras 3 durante los giros:
```
6
```
(Una sola rotación larga como `R1000` desde 50 cruza el 0 diez veces.)

## Resultados
- Ejemplo del enunciado: Parte 1 = `3`, Parte 2 = `6`.
- Resultado real: Parte 1 = `1036`, Parte 2 = `6228`.

## El algoritmo (breve)
El dial es **aritmética módulo 100** (pasado el 99 vuelve al 0). Cada rotación mueve la
posición: a la derecha `(pos + pasos) % 100`, a la izquierda
`((pos - pasos) % 100 + 100) % 100`.
- **Parte 1:** por cada rotación, rota el dial y suma 1 si la posición final es 0.
- **Parte 2:** cuenta los cruces por 0 *durante* el giro con una fórmula O(1) (sin
  simular paso a paso). A la derecha: `(pos + pasos) / 100`; a la izquierda:
  `(pasos + (100 - pos) % 100) / 100`.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: lee el input, llama al parser y ejecuta el solver una
  vez por cada parte, inyectando la estrategia correspondiente.
- **`RotationParser`** *(Parser)*: convierte cada línea del input (p.ej. `"L68"`) en un `RotationVO`. Solo parsea, no calcula.
- **`RotationVO`** *(Value Object)*: representa una rotación inmutable (dirección `L`/`R`
  y número de pasos). Solo datos.
- **`DialModel`** *(Modelo)*: encapsula el dial; guarda la posición actual (0-99) y sabe
  `rotate(rotation)` y `countZeroCrossings(rotation)`. Aquí vive la aritmética modular.
- **`DialCounterInterface`** *(Strategy)*: el contrato `countForRotation(dial, rotation)`.
- **`DialCounterPart1`** / **`DialCounterPart2`** *(ConcreteStrategy)*: implementan la
  regla de cada parte (acaba en 0 / cruces por 0).
- **`SafeCombinationSolver`** *(Context)*: recibe una estrategia, crea un `DialModel` y
  recorre las rotaciones sumando lo que la estrategia devuelve.

**Flujo:** `Main` → `RotationParser` produce la lista de `RotationVO` → `Main` crea un `SafeCombinationSolver` inyectándole una estrategia `DialCounterInterface` (`DialCounterPart1` o `DialCounterPart2`) → el solver recorre las rotaciones sobre un `DialModel` y, por cada una, delega el conteo en la estrategia y devuelve la suma. Cada flecha es una dependencia hacia una **abstracción**, no hacia una clase concreta.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: cada clase hace una sola cosa (el parser parsea, el modelo modela el
  dial, la estrategia cuenta). Nada mezcla responsabilidades.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: `SafeCombinationSolver` no conoce las clases concretas de conteo,
  solo la interfaz; cambiar de parte no le afecta.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: lo común vive en el paquete base y lo exclusivo de cada parte en `a`/`b`,
  de modo que las piezas son intercambiables sin tocar el resto.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: los nombres dicen lo que son (`SafeCombinationSolver`,
  `DialCounterPart1`, `countZeroCrossings`), sin necesidad de comentarios que expliquen el
  qué.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: `DialCounterInterface` muestra *qué* se hace (contar) y oculta *cómo*.

### 2. Principios SOLID
- **SRP (Responsabilidad Única)** *(una clase, una sola razón para cambiar)*: `RotationParser`, `RotationVO`, `DialModel`,
  `DialCounterPart1`/`Part2`, `SafeCombinationSolver`: cada una con una única razón para
  cambiar.
- **OCP (Abierto/Cerrado)** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 se añade con una clase nueva (`DialCounterPart2`)
  sin modificar el solver ni la Parte 1.
- **LSP (Sustitución de Liskov)** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: `Part1` y `Part2` son intercambiables vía
  `DialCounterInterface`; el solver funciona igual con cualquiera.
- **ISP (Segregación de Interfaces)** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `DialCounterInterface` tiene un único método.
- **DIP (Inversión de Dependencias)** *(depender de abstracciones, no de implementaciones concretas)*: el solver depende de la abstracción, no de las
  concretas.

### 3. Otros principios y leyes aplicados
- **DRY (no repetir código)** *(no repetir conocimiento: cada cosa definida una sola vez)*: la aritmética del dial está una sola vez en `DialModel`;
  las dos estrategias la reutilizan en lugar de duplicarla.
- **YAGNI (You Aren't Gonna Need It)** *(no añadas lo que no necesitas ahora)*: no se añaden abstracciones que no hacen falta (ni
  fábricas, ni configuración); solo lo que el problema pide.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver **compone** una estrategia (la tiene
  como atributo) en vez de heredar comportamientos; las dos partes no heredan entre sí.
- **Ley de Demeter ("no hables con extraños")** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: el solver solo habla con sus
  colaboradores directos (la interfaz y el modelo); no accede a las tripas de nadie.
- **Diseño por contrato + principio de mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: `DialCounterInterface` expone
  solo lo necesario (un método); el `RotationVO` es inmutable, así que su comportamiento
  es predecible (**principio de mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: la estrategia se inyecta por el constructor del Context.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: se sigue la estructura estándar de Maven y el
  input vive en `src/main/resources` por convención, sin configuración extra.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `SafeCombinationSolver` — posee el bucle (crea el dial, recorre las
  rotaciones, acumula) y delega la regla en la estrategia inyectada.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `DialCounterInterface` — el contrato `countForRotation`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `DialCounterPart1` (cuenta si acaba en 0) y `DialCounterPart2`
  (cuenta los cruces por 0).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class SafeCombinationSolver {
        -counter: DialCounterInterface
        +solve(rotations) int
    }
    class DialCounterInterface { <<Interface>> +countForRotation(dial, rotation) int }
    class DialCounterPart1 { +countForRotation(dial, rotation) int }
    class DialCounterPart2 { +countForRotation(dial, rotation) int }
    class DialModel {
        +rotate(rotation) void
        +countZeroCrossings(rotation) int
        +getPosition() int
    }
    class RotationVO { <<Record>> +direction() char +steps() int }
    class RotationParser { +parse(line) RotationVO }

    Main ..> SafeCombinationSolver : usa
    Main ..> RotationParser : usa
    Main ..> DialCounterPart1 : instancia
    Main ..> DialCounterPart2 : instancia
    SafeCombinationSolver --> DialCounterInterface : depende de
    DialCounterPart1 ..|> DialCounterInterface : implementa
    DialCounterPart2 ..|> DialCounterInterface : implementa
    DialCounterPart1 ..> DialModel : opera
    DialCounterPart2 ..> DialModel : opera
    RotationParser ..> RotationVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia01/
├── pom.xml                             (Java 17, JUnit 5)
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day01/
    │   │       ├── DialCounterInterface.java   ← común (Strategy)
    │   │       ├── RotationVO.java             ← común (Value Object)
    │   │       ├── RotationParser.java         ← común (Parser)
    │   │       ├── DialModel.java              ← común (Modelo)
    │   │       ├── SafeCombinationSolver.java  ← común (Context/orquestador)
    │   │       ├── Main.java                   ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── DialCounterPart1.java    ← EXCLUSIVO Parte 1
    │   │       └── b/
    │   │           └── DialCounterPart2.java    ← EXCLUSIVO Parte 2
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day01/
                └── Day01Test.java
```
Las clases **comunes** a las dos partes viven en el paquete base `software.aoc.day01`; lo
**exclusivo** de cada parte va en `software.aoc.day01.a` (Parte 1) y `software.aoc.day01.b` (Parte 2).

## Fundamentos, principios y patrones NO aplicados (y por qué)
Saber cuándo **no** aplicar algo es parte del criterio de diseño. Se descartaron, a
propósito:
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. El cableado lo hace `Main` (Composition Root) con `new`;
  con dos estrategias conocidas, una fábrica solo añadiría indirección (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay ningún recurso global único que compartir; un Singleton metería
  estado global oculto y dificultaría los tests.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa uno propio; se recorre con `for-each`/streams,
  que ya usan el `Iterator` de las colecciones de Java.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay ninguna librería externa con interfaz incompatible que envolver.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que añadir dinámicamente en capas a un objeto;
  cada estrategia tiene un comportamiento único y cerrado.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay relación uno-a-muchos con notificación de cambios de estado; el
  flujo es una tubería directa (parsear → contar → sumar).
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay que encapsular peticiones como objetos para encolarlas o deshacerlas.
- **Herencia entre las partes:** `Part2` no hereda de `Part1`; no hay relación "es-un",
  son dos reglas distintas que comparten la interfaz → composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day01Test`:
- **Parte 1 sobre el ejemplo (= 3)** — valida el algoritmo de contar cuando el dial acaba en 0 contra el valor documentado.
- **Parte 2 sobre el ejemplo (= 6)** — valida el conteo de cruces por 0 (durante y al final de cada rotacion).
- **`DialModel`: R1000 desde 50 cruza el 0 diez veces** — prueba el caso límite que avisa el enunciado (una rotacion larga pasa por 0 varias veces); es donde mas fácil es equivocarse en la Parte 2.
- **La rotacion es circular (módulo 100)** — 50->R60->10 y 10->L20->90: verifica la aritmética circular del dial, base de todo el dia.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`RotationVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`RotationParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`SafeCombinationSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`DialCounterPart1`**: sin estado: calcula con variables locales.
- **`DialCounterPart2`**: sin estado: calcula con variables locales.
- **`DialCounterInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables (a proposito)**
- **`DialModel`**: muta: lleva la posicion del dial (`position`) que cambia en cada rotacion de la simulacion. Es correcto que sea mutable: representa un *proceso* con estado que evoluciona, no un dato.
## Detalles del código a destacar
- **Fórmula O(1) en vez de simular:** los pasos pueden ser enormes; simular paso a paso
  sería lento. La división entera cuenta directamente cuántos múltiplos de 100 se cruzan.
- **Se cuenta ANTES de rotar:** la fórmula de cruces usa la posición de **partida**, así
  que `DialCounterPart2` cuenta primero y rota después. Si rotara antes, el cálculo
  saldría mal.
- **El `+100` en la izquierda:** en Java el `%` de un número negativo puede dar negativo;
  sumar 100 y volver a aplicar `%` garantiza un resultado entre 0 y 99.
- **La "física" del dial vive en `DialModel`:** el modelo es quien conoce que hay 100
  posiciones; las estrategias solo deciden *qué* cuentan.
