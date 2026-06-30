# Advent of Code 2025 - Day 9: Movie Theater

Proyecto **Maven** con la solución del **Día 9**. Hay losetas rojas con coordenadas; hay
que encontrar el rectángulo de mayor área con esas losetas como esquinas.

## Qué pide el ejercicio
- **Parte 1:** encontrar el **rectángulo de área máxima** cuyas dos esquinas opuestas sean
  losetas rojas (sin más restricciones).
- **Parte 2:** igual, pero el rectángulo debe **caber entero dentro del polígono** que
  forman las losetas (no puede salirse de la figura).

## El ejemplo paso a paso
El input son las posiciones de las losetas **rojas** (`x,y`):
```
7,1
11,1
11,7
9,7
9,5
2,5
2,3
7,3
```
Que sobre el tablero se ven así (`#` = roja):
```
..............
.......#...#..
..............
..#....#......
..............
..#......#....
..............
.........#.#..
..............
```

**Parte 1** — mayor **área** de un rectángulo con dos rojas como esquinas opuestas (entre `2,5` y `11,1`):
```
50
```

**Parte 2** — el rectángulo solo puede contener casillas **rojas o verdes** (las rojas unidas por líneas forman un contorno cerrado; su interior es verde). El mayor que cabe entero (entre `9,5` y `2,3`):
```
24
```

## Resultados
- Resultado real: Parte 1 = `4786902990`, Parte 2 = `1571016172`.

## El algoritmo (breve)
El área se mide **inclusiva**: `(|dx|+1) × (|dy|+1)` (entre la columna 2 y la 11 hay 10
losetas, no 9; por eso el `+1`).
- **Parte 1 (fuerza bruta O(n²)):** prueba todos los pares de losetas como esquinas
  opuestas y se queda con el área mayor.
- **Parte 2 (bandas + sparse table):** el rectángulo debe caber en el polígono. Se
  descompone el polígono en **bandas horizontales** de cobertura constante
  (`PolygonBandBuilder`, scanline con intervalo half-open `[yLo, yHi)`). Para cada par de
  losetas se consulta en O(1) (con una **sparse table**, `BandRangeQuery`) el `maxLeft` y
  el `minRight` de las bandas que abarca; si `maxLeft <= xLo` y `minRight >= xHi`, cabe.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: cablea todo: parsea las losetas e inyecta cada estrategia en su `TheaterSolver`.
- **`TileParser`** *(Parser)*: convierte cada línea `"x,y"` del input en un `RedTileVO`. Solo parsea, no calcula.
- **`RedTileVO`** *(Value Object)*: una loseta roja con sus coordenadas `(x, y)`. Solo datos, inmutable.
- **`AreaFinderInterface`** *(Strategy)*: el contrato común de las dos partes, `findMaxArea(tiles)`.
- **`AreaFinderPart1`** *(ConcreteStrategy)*: resuelve la Parte 1. **Algoritmo:** fuerza bruta O(n²) sobre todos los pares de losetas, calculando el área de cada rectángulo y quedándose con la mayor.
- **`AreaFinderPart2`** *(ConcreteStrategy)*: resuelve la Parte 2. **Algoritmo:** descompone el polígono en bandas (`PolygonBandBuilder`) y, con la `BandRangeQuery`, comprueba en O(1) por par de losetas si el rectángulo cabe solo en zona roja/verde; se queda con el mayor válido.
- **`PolygonBandBuilder`** *(Builder)*: descompone el polígono en franjas (`BandVO`) recorriéndolo por niveles (barrido horizontal). Construir las bandas es una responsabilidad distinta de consultarlas, por eso es su propia clase (SRP).
- **`BandVO`** *(Value Object)*: una banda representa filas del polígono iguales y consecutivas, si llega una fila distinta es uuna nueva banda, si es igual, pero no consecutiva es otra banda. Es la pieza que permite tratar el polígono por tramos en lugar de celda a celda. Solo datos, inmutable.
- **`BandRangeQuery`** *(estructura de consulta — sparse table)*: sirve para comprobar muy rápido si un rectángulo cabe entero dentro del polígono. Precalcula una tabla que responde en O(1) "¿cuál es el borde útil (`maxLeft`/`minRight`) en este rango de bandas?". 
- **`TheaterSolver`** *(Context)*: orquesta. Pasa las losetas a la estrategia inyectada y devuelve su resultado; no calcula áreas él mismo.

**Flujo:** `Main` → `TileParser` produce `List<RedTileVO>` → `Main` crea `TheaterSolver` con una estrategia `AreaFinderInterface` (`AreaFinderPart1` o `AreaFinderPart2`) → la estrategia decide *cómo* busca el área máxima. La Parte 2, además, descompone el polígono en `BandVO` con `PolygonBandBuilder` y las consulta en O(1) con `BandRangeQuery`.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: `PolygonBandBuilder` solo construye bandas; `BandRangeQuery` solo
  consulta rangos; cada estrategia, un algoritmo.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: el solver depende de la interfaz, no de las concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común en base; algoritmos en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `TheaterSolver`, `findMaxArea`, `rangeMinRight`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz oculta fuerza bruta vs bandas.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `TileParser`, `RedTileVO`/`BandVO`, `PolygonBandBuilder`, `BandRangeQuery`,
  `AreaFinderPart1`/`Part2`, `TheaterSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade clases nuevas; la Parte 1 no se toca.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos estrategias son sustituibles vía `AreaFinderInterface`.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `AreaFinderInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `TheaterSolver` depende de la abstracción.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: la fórmula del área inclusiva y las consultas de banda están centralizadas; no
  se repiten entre partes.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: la Parte 1 se queda en O(n²) (basta); no se sobre-diseña.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la estrategia; `AreaFinderPart2`
  compone su `PolygonBandBuilder`.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: la estrategia consulta a `BandRangeQuery` por sus métodos, sin tocar
  sus tablas internas.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: interfaz de un método; VO inmutables
  (**mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: la estrategia se inyecta por el constructor.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `TheaterSolver` — pasa las losetas a la estrategia.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `AreaFinderInterface` — el contrato `findMaxArea(tiles)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `AreaFinderPart1` (fuerza bruta) y `AreaFinderPart2` (bandas +
  sparse table).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class TheaterSolver { -finder: AreaFinderInterface +solve(tiles) long }
    class AreaFinderInterface { <<Interface>> +findMaxArea(tiles) long }
    class AreaFinderPart1 { +findMaxArea(tiles) long }
    class AreaFinderPart2 { -bandBuilder: PolygonBandBuilder +findMaxArea(tiles) long }
    class PolygonBandBuilder { +build(tiles) List~BandVO~ }
    class BandRangeQuery { +rangeMinRight(l, r) long +rangeMaxLeft(l, r) long }
    class RedTileVO { <<Record>> +x() long +y() long }
    class BandVO { <<Record>> +leftX() long +rightX() long }
    class TileParser { +parse(lines) List~RedTileVO~ }

    Main ..> TileParser : usa
    Main ..> TheaterSolver : usa
    Main ..> AreaFinderPart1 : instancia
    Main ..> AreaFinderPart2 : instancia
    TheaterSolver --> AreaFinderInterface : depende de
    AreaFinderPart1 ..|> AreaFinderInterface : implementa
    AreaFinderPart2 ..|> AreaFinderInterface : implementa
    AreaFinderPart2 --> PolygonBandBuilder : usa
    AreaFinderPart2 ..> BandRangeQuery : usa
    PolygonBandBuilder ..> BandVO : crea
    BandRangeQuery ..> BandVO : usa
    TileParser ..> RedTileVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia09/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day09/
    │   │       ├── AreaFinderInterface.java     ← común (Strategy)
    │   │       ├── RedTileVO.java                ← común (Value Object)
    │   │       ├── BandVO.java                   ← común (Value Object)
    │   │       ├── TileParser.java               ← común (Parser)
    │   │       ├── PolygonBandBuilder.java        ← común (constructor de bandas)
    │   │       ├── BandRangeQuery.java            ← común (sparse table)
    │   │       ├── TheaterSolver.java             ← común (Context/orquestador)
    │   │       ├── Main.java                       ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── AreaFinderPart1.java        ← EXCLUSIVO Parte 1 (fuerza bruta)
    │   │       └── b/
    │   │           └── AreaFinderPart2.java        ← EXCLUSIVO Parte 2 (bandas)
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day09/
                └── Day09Test.java
```
Las clases **comunes** (incluidas `PolygonBandBuilder` y `BandRangeQuery`, del dominio
común aunque solo las use la Parte 2) viven en `software.aoc.day09`; lo **exclusivo** de cada parte en
`software.aoc.day09.a` y `software.aoc.day09.b`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con bucles/streams.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las partes:** usan algoritmos distintos → composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day09Test`:
- **Parte 1: area maxima del rectangulo = 20** — valida la busqueda O(n^2) del mayor rectangulo entre pares.
- **Parte 2: en un polígono concavo la restriccion reduce el area (24 < 50)** — usa el polígono completo del enunciado; comprueba que la Parte 2 (solo rojo/verde) da 24 frente a los 50 sin restriccion, ejercitando de verdad la geometría de bandas (un test con un rectangulo no valdria: su interior es todo verde).
- **Parte 1: area inclusiva con el ejemplo (2,5)-(11,1) = 50** — prueba la fórmula inclusiva `(|dx|+1)x(|dy|+1)`, un error tipico si se usa la exclusiva.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`RedTileVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`BandVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`PolygonBandBuilder`**: sin estado: transforma las losetas en bandas y las devuelve; no guarda nada.
- **`BandRangeQuery`**: inmutable: precalcula las tablas (sparse table) en el constructor (campos `final`) y despues solo responde consultas.
- **`TileParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`TheaterSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`AreaFinderPart1`**: sin estado: calcula con variables locales.
- **`AreaFinderPart2`**: sin estado: calcula con variables locales.
- **`AreaFinderInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **El `+1` del área inclusiva:** es el error más fácil de cometer; se cuentan losetas, no
  distancias.
- **Parte 1 es fuerza bruta y está bien que lo sea:** O(n²) basta para el tamaño del input
  (YAGNI).
- **Parte 2 cambia de estrategia por necesidad:** comprobar "¿cabe en el polígono?" por
  fuerza bruta sería caro; las bandas + sparse table dejan cada consulta en O(1).
- **Scanline half-open `[yLo, yHi)`:** evita contar dos veces las fronteras entre bandas.
- **`long`:** coordenadas grandes y área > 4 × 10⁹ superan `int`.
