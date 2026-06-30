# Advent of Code 2025 - Day 6: Worksheet (operaciones en grid)

Proyecto **Maven** con la solución del **Día 6**. El input es una hoja con números y
operadores dispuestos en un grid; cada "problema" combina números con una operación.

## Qué pide el ejercicio
- **Parte 1:** leer cada problema **por filas** (los dígitos de cada número en
  horizontal), aplicar su operación (`+` o `*`) y **sumar** todos los resultados.
- **Parte 2:** leer los números **por columnas**, de derecha a izquierda, donde la fila de
  **arriba** es la cifra más significativa; aplicar la operación y sumar.

## El ejemplo paso a paso
El input es una hoja con varios problemas en horizontal; cada problema tiene sus números en columna y, debajo, el símbolo de la operación, separados por una columna de espacios. El ejemplo:
```
123 328  51 64 
 45 64  387 23 
  6 98  215 314
*   +   *   +  
```

**Parte 1** — leer cada problema **por filas**:
```
123 * 45 * 6   = 33210
328 + 64 + 98  = 490
51 * 387 * 215 = 4243455
64 + 23 + 314  = 401
```
Total `33210 + 490 + 4243455 + 401`:
```
4277556
```

**Parte 2** — leer **por columnas y de derecha a izquierda** (cada número en su columna, el más significativo arriba):
```
4 + 431 + 623   = 1058     (columna más a la derecha)
175 * 581 * 32  = 3253600
8 + 248 + 369   = 625
356 * 24 * 1    = 8544      (columna más a la izquierda)
```
Total:
```
3263827
```

## Resultados
- Ejemplo del enunciado: Parte 1 = `33210`, Parte 2 = `8544`.
- Resultado real: Parte 1 = `4076006202939`, Parte 2 = `7903168391557`.

## El algoritmo (breve)
Cada problema tiene unos números y un operador. La diferencia entre partes es **cómo se
leen los números** del grid:
- **Parte 1:** se leen por **filas** (lectura horizontal normal).
- **Parte 2:** se leen por **columnas**, de derecha a izquierda; dentro de cada número, la
  fila superior es la cifra más significativa.

Una vez leídos los números, se aplica la operación (`+` suma, `*` multiplica) y se suman
todos los resultados.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: parsea e inyecta la lectura correspondiente.
- **`WorksheetParser`** *(Parser)*: trocea la hoja en problemas, aplica el padding y crea cada `ProblemVO`. Solo parsea, no calcula.
- **`ProblemVO`** *(Value Object)*: los datos de un problema: sus líneas de números ya
  con padding (`numberLines`, `List<String>`), el rango de columnas `[columnStart,
  columnEnd)` que ocupa y el operador. Inmutable (copia defensiva de las líneas).
- **`NumberReaderInterface`** *(Strategy de lectura)*: el contrato `readNumbers(problem)`.
- **`NumberReaderPart1`** / **`NumberReaderPart2`** *(ConcreteStrategy)*: leer por filas /
  por columnas.
- **`Operation`** *(enum-Strategy)*: `ADD`/`MULTIPLY`; cada constante sabe `apply(a,b)` y
  `fromSymbol(c)` devuelve la operación de un carácter.
- **`ProblemEvaluator`** *(Context intermedio)*: combina una lectura + la operación para
  evaluar un problema.
- **`WorksheetSolver`** *(Context de alto nivel)*: recorre los problemas y suma.

**Flujo:** `Main` → `WorksheetParser` produce `List<ProblemVO>` → `Main` crea un `ProblemEvaluator` con una estrategia de lectura `NumberReaderInterface` (`NumberReaderPart1` o `NumberReaderPart2`) y se lo pasa a `WorksheetSolver` → el solver, por cada `ProblemVO`, pide su valor al `ProblemEvaluator`, que **lee** los números (la estrategia) y **aplica** la operación (`Operation`). Dos estrategias combinadas.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: lectura, operación, evaluación y orquestación están separadas en
  clases distintas.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: `ProblemEvaluator` depende de `NumberReaderInterface`, no de las
  lecturas concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común (incluidas `Operation` y `ProblemEvaluator`) en base; las lecturas
  en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `WorksheetSolver`, `ProblemEvaluator`, `NumberReaderPart2`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: las dos interfaces (lectura y operación) ocultan el cómo.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `WorksheetParser`, `ProblemVO`, `Operation`, `NumberReaderPart1`/`Part2`,
  `ProblemEvaluator`, `WorksheetSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: se añade una operación (constante del enum) o una lectura (clase nueva) sin
  tocar lo demás.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las lecturas son sustituibles vía `NumberReaderInterface`.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `NumberReaderInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `ProblemEvaluator` y `WorksheetSolver` dependen de abstracciones.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: la evaluación (leer + operar) se escribe una vez en `ProblemEvaluator`, común a
  las dos partes; solo cambia la lectura inyectada.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: no se monta una jerarquía de clases para las operaciones (basta un enum con
  comportamiento).
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: `ProblemEvaluator` **compone** una lectura y una
  operación en vez de heredar.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: el solver habla con el evaluador; el evaluador con la interfaz de
  lectura y con `Operation`; nadie hurga en el grid de otro.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: interfaces de un solo método; `ProblemVO`
  con copia defensiva → **mínima sorpresa**.
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: la lectura se inyecta; la operación se resuelve con
  `Operation.fromSymbol`.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrones (doble Strategy + enum-Strategy, roles)
- **Strategy de lectura** — **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `ProblemEvaluator`. **Strategy (interfaz):**
  `NumberReaderInterface`. **ConcreteStrategy:** `NumberReaderPart1` (filas) y `Part2`
  (columnas).
- **Strategy de operación (enum)** *(el contrato común de las estrategias intercambiables)*: `Operation` es la estrategia y sus constantes
  `ADD`/`MULTIPLY` son las ConcreteStrategy.
- **Orquestador general:** `WorksheetSolver` es el Context de alto nivel que recorre los
  problemas.

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class WorksheetSolver { -evaluator: ProblemEvaluator +solve(problems) long }
    class ProblemEvaluator { -reader: NumberReaderInterface +evaluate(problem) long }
    class NumberReaderInterface { <<Interface>> +readNumbers(problem) List~Long~ }
    class NumberReaderPart1 { +readNumbers(problem) List~Long~ }
    class NumberReaderPart2 { +readNumbers(problem) List~Long~ }
    class Operation { <<enumeration>> ADD MULTIPLY +apply(a, b) long +fromSymbol(c)$ Operation }
    class ProblemVO { +numberLines() List~String~ +columnStart() int +columnEnd() int +operator() char }
    class WorksheetParser { +parse(lines) List~ProblemVO~ }

    Main ..> WorksheetParser : usa
    Main ..> WorksheetSolver : usa
    Main ..> ProblemEvaluator : usa
    Main ..> NumberReaderPart1 : instancia
    Main ..> NumberReaderPart2 : instancia
    WorksheetSolver --> ProblemEvaluator : usa
    ProblemEvaluator --> NumberReaderInterface : depende de
    ProblemEvaluator ..> Operation : usa
    NumberReaderPart1 ..|> NumberReaderInterface : implementa
    NumberReaderPart2 ..|> NumberReaderInterface : implementa
    WorksheetParser ..> ProblemVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia06/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day06/
    │   │       ├── NumberReaderInterface.java   ← común (Strategy de lectura)
    │   │       ├── Operation.java               ← común (enum-Strategy de operación)
    │   │       ├── ProblemEvaluator.java         ← común (Context lectura+operación)
    │   │       ├── ProblemVO.java                ← común (Value Object)
    │   │       ├── WorksheetParser.java          ← común (Parser)
    │   │       ├── WorksheetSolver.java          ← común (Context/orquestador)
    │   │       ├── Main.java                      ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── NumberReaderPart1.java     ← EXCLUSIVO Parte 1 (por filas)
    │   │       └── b/
    │   │           └── NumberReaderPart2.java     ← EXCLUSIVO Parte 2 (por columnas)
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day06/
                └── Day06Test.java
```
Las clases **comunes** (incluidas `Operation` y `ProblemEvaluator`) viven en el paquete
base `software.aoc.day06`; lo **exclusivo** de cada parte (la forma de lectura) en `software.aoc.day06.a` y
`software.aoc.day06.b`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`. `Operation.fromSymbol` es un
  método del propio enum, no una fábrica de objetos (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con bucles/streams.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las lecturas:** `Part2` no hereda de `Part1` → composición sobre
  herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day06Test`:
- **Parte 1: lectura por filas -> 33210** — valida la lectura horizontal de un problema.
- **Parte 2: lectura por columnas (der->izq) -> 8544** — valida la lectura 'cefalopoda' en vertical y de derecha a izquierda.
- **`Operation`: + suma y * multiplica** — unit test del enum-Strategy: cada constante aplica su operacion sobre una lista.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`ProblemVO`**: `final class`: inmutable a mano — campos `final` y copia defensiva de las lineas (`List.copyOf`).
- **`Operation`**: `enum`: sus constantes (`ADD`, `MULTIPLY`) son unicas e inmutables.
- **`ProblemEvaluator`**: sin estado mutable: guarda referencias `final` a sus estrategias (lectura + operacion).
- **`WorksheetParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`WorksheetSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`NumberReaderPart1`**: sin estado: calcula con variables locales.
- **`NumberReaderPart2`**: sin estado: calcula con variables locales.
- **`NumberReaderInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **DOBLE Strategy:** hay dos ejes que varían de forma independiente, y cada uno es una
  estrategia: (1) **cómo leer los números** (`NumberReaderInterface`: filas / columnas) y
  (2) **qué operación aplicar** (`Operation`, un **enum como Strategy**: `ADD`/`MULTIPLY`,
  con `fromSymbol`).
- **El enum `Operation` es un Strategy en miniatura:** cada constante implementa su
  `apply`; añadir una operación es añadir una constante, sin tocar el resto (OCP).
- **Padding en el parser:** las filas se rellenan a la misma anchura para poder leer por
  columnas sin desbordar índices.
- **`long`:** los resultados reales pasan de 4 × 10¹², fuera de `int`.
