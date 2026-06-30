# Advent of Code 2025 - Day 8: Cajas de empalme 3D

Proyecto **Maven** con la solución del **Día 8**. Hay cajas con coordenadas 3D que se
conectan por orden de cercanía, formando circuitos.

## Qué pide el ejercicio
- **Parte 1:** conectar las **1000 parejas de cajas más cercanas** y multiplicar los
  tamaños de los **3 circuitos más grandes**.
- **Parte 2:** seguir conectando parejas (de la más cercana a la más lejana) hasta que
  **todas las cajas queden en un único circuito**; dar el producto de las X de las dos
  cajas de la **última conexión** que unifica el conjunto.

## El ejemplo paso a paso
El input es una lista de posiciones de cajas en 3D (`x,y,z`). El ejemplo (20 cajas):
```
162,817,812
57,618,57
906,360,560
592,479,940
352,342,300
466,668,158
542,29,236
431,825,988
739,650,466
52,470,668
216,146,977
819,987,18
117,168,530
805,96,715
346,949,466
970,615,88
941,993,340
862,61,35
984,92,344
425,690,689
```
Se conectan las parejas **más cercanas**; al conectarlas quedan en el mismo circuito.

**Parte 1** — tras las 10 conexiones más cortas (1000 en el real), multiplicar los tamaños de los **3 circuitos mayores** (quedan de 5, 4 y 2):
```
5 * 4 * 2 = 40
```

**Parte 2** — seguir conectando hasta **un solo circuito** y multiplicar las X de las **dos últimas cajas** conectadas (`216,146,977` y `117,168,530`):
```
216 * 117 = 25272
```

## Resultados
- Resultado real: Parte 1 = `117000`, Parte 2 = `8368033065`.

> ⚠️ **Para la defensa:** la Parte 1 conecta **1000 parejas**, así que solo tiene sentido
> con el input real del puzzle (~1000 cajas, que deja varios circuitos). Coloca siempre tu
> `input.txt` real en `src/main/resources/`.

## El algoritmo (breve)
Se calculan las distancias **al cuadrado** entre todas las parejas y se ordenan **una sola
vez**. Luego se conectan con **Union-Find** (DSU con path compression y union by size).
- **Parte 1:** conecta las 1000 parejas más cercanas y multiplica los tamaños de los **3
  circuitos mayores**.
- **Parte 2:** sigue conectando hasta que todo forme **un único circuito**; la **última
  fusión** real (la que une dos circuitos distintos) da el producto de las X de sus cajas.

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: llama al parser e inyecta cada estrategia.
- **`PointParser`** *(Parser)*: convierte cada línea en un `Point3DVO`. Solo parsea, no calcula.
- **`Point3DVO`** *(Value Object)*: Es una coordenada (x, y, z) 3D inmutable, pero con un comportamiento propio: squaredDistanceTo(otro). Calcula la distancia al cuadrado (no la raíz) porque para ordenar por cercanía da igual.
- **`CircuitConnectorModel`** *(Modelo)*: ordena las distancias de las parejas **una vez** y ofrece dos formas de conectar
  `connectNPairs(n)` y `connectUntilUnified()`.
- **`UnionFind`** *(estructura DSU)*: lleva la cuenta de qué cosas están agrupadas juntas según las vas uniendo. Conectividad por índices; `union` devuelve si fusionó. 
- **`CircuitState`** *(snapshot)*: se encarga de sacar una lista de tamaños de cada circuito, ordenada de mayor a menor cada circuito. Resume los tamaños de los circuitos; da `topThreeProduct`. 
- **`ConnectionVO`** *(Value Object)*: una pareja conectada (from, to); sabe `xProduct()`. Lo crea el Model durante el cálculo.
- **`CircuitMetricInterface`** *(Strategy)*: el contrato `compute(connector)`.
- **`CircuitMetricPart1`** / **`CircuitMetricPart2`** *(ConcreteStrategy)*: estrategia de la Parte 1: conecta 1000 pares y pide el producto de los 3 circuitos mayores. Una línea: connector.connectNPairs(1000).topThreeProduct().
Estrategia de la Parte 2: conecta hasta unificar todo y devuelve el producto de las X de la última fusión: connector.connectUntilUnified().xProduct().
- **`PlaygroundSolver`** *(Context)*: recibe la métrica y le pasa el connector. No calcula.

**Flujo:** `Main` → `PointParser` produce los `Point3DVO` → `Main` crea un `CircuitConnectorModel` (que ordena las parejas por distancia al cuadrado) y un `PlaygroundSolver` con una estrategia `CircuitMetricInterface` (`CircuitMetricPart1` o `CircuitMetricPart2`) → el solver pide a la métrica que calcule sobre el connector: este conecta con `UnionFind`, la Parte 1 resume el estado en un `CircuitState` y la Parte 2 obtiene la última fusión como `ConnectionVO`.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: `UnionFind` solo conectividad, `CircuitState` solo el resumen, el
  connector solo orquesta las conexiones.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: `PlaygroundSolver` depende de la interfaz; `UnionFind` no depende
  del dominio (solo índices).
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común (incluidos `UnionFind`/`CircuitState`) en base; métricas en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `connectUntilUnified`, `topThreeProduct`, `squaredDistanceTo`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz oculta qué métrica se calcula.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `PointParser`, `Point3DVO`/`ConnectionVO`, `UnionFind`, `CircuitConnectorModel`,
  `CircuitState`, `CircuitMetricPart1`/`Part2`, `PlaygroundSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade una clase nueva; nada más se toca.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos métricas son sustituibles vía `CircuitMetricInterface`.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `CircuitMetricInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `PlaygroundSolver` depende de la abstracción; `UnionFind` no depende del dominio.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: las parejas se ordenan **una sola vez** en el connector y las dos partes las
  reutilizan; nada de recalcular.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: distancia al cuadrado en `long` en vez de `double`+raíz (no hace falta).
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la métrica; el connector compone
  un `UnionFind`.
- **Ley de Demeter / bajo acoplamiento** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: `UnionFind` con índices `int` no "habla" con el
  dominio; el solver habla solo con la interfaz y el connector.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: interfaz de un método; los VO inmutables
  (**mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: la métrica se inyecta por el constructor.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `PlaygroundSolver` — recibe la métrica y le pasa el connector.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `CircuitMetricInterface` — el contrato `compute(connector)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `CircuitMetricPart1` (producto del top-3) y `CircuitMetricPart2`
  (X de la última conexión).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class PlaygroundSolver { -metric: CircuitMetricInterface +solve(connector) long }
    class CircuitMetricInterface { <<Interface>> +compute(connector) long }
    class CircuitMetricPart1 { +compute(connector) long }
    class CircuitMetricPart2 { +compute(connector) long }
    class CircuitConnectorModel { +connectNPairs(n) CircuitState +connectUntilUnified() ConnectionVO }
    class UnionFind { +union(a, b) boolean +getComponentCount() int }
    class CircuitState { +topThreeProduct() long }
    class Point3DVO { <<Record>> +squaredDistanceTo(other) long }
    class ConnectionVO { <<Record>> +xProduct() long }
    class PointParser { +parse(lines) List~Point3DVO~ }

    Main ..> PointParser : usa
    Main ..> PlaygroundSolver : usa
    Main ..> CircuitMetricPart1 : instancia
    Main ..> CircuitMetricPart2 : instancia
    PlaygroundSolver --> CircuitMetricInterface : depende de
    CircuitMetricPart1 ..|> CircuitMetricInterface : implementa
    CircuitMetricPart2 ..|> CircuitMetricInterface : implementa
    CircuitMetricPart1 ..> CircuitConnectorModel : usa
    CircuitMetricPart2 ..> CircuitConnectorModel : usa
    CircuitConnectorModel --> UnionFind : usa
    CircuitConnectorModel ..> CircuitState : crea
    CircuitConnectorModel ..> ConnectionVO : crea
    CircuitConnectorModel --> Point3DVO : contiene
    PointParser ..> Point3DVO : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia08/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day08/
    │   │       ├── CircuitMetricInterface.java   ← común (Strategy)
    │   │       ├── Point3DVO.java                 ← común (Value Object)
    │   │       ├── ConnectionVO.java              ← común (Value Object)
    │   │       ├── UnionFind.java                 ← común (estructura DSU)
    │   │       ├── CircuitState.java              ← común (snapshot)
    │   │       ├── CircuitConnectorModel.java     ← común (Modelo)
    │   │       ├── PointParser.java               ← común (Parser)
    │   │       ├── PlaygroundSolver.java          ← común (Context/orquestador)
    │   │       ├── Main.java                       ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── CircuitMetricPart1.java     ← EXCLUSIVO Parte 1
    │   │       └── b/
    │   │           └── CircuitMetricPart2.java     ← EXCLUSIVO Parte 2
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day08/
                └── Day08Test.java
```
Las clases **comunes** (incluidas `UnionFind` y `CircuitState`) viven en el paquete base
`software.aoc.day08`; lo **exclusivo** de cada parte en `software.aoc.day08.a` y `software.aoc.day08.b`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: `UnionFind` se instancia por cálculo; un Singleton sería incorrecto
  (estado compartido entre partes).
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con streams/bucles.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las partes:** miden cosas distintas → composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day08Test`:
- **connectNPairs(1): producto de los 3 circuitos mayores = 2** — tras una conexion los tamanos son 2,1,1; prueba que `CircuitState.topThreeProduct()` los resume bien.
- **Parte 2: producto X de la última fusión = 10** — valida que detecta la conexion que unifica todo y multiplica sus X.
- **`Point3DVO`: distancia al cuadrado (1 y 100)** — unit test del VO: distancia sin raiz para ordenar con `long` exacto.
- **`UnionFind`: union devuelve true solo si fusiona componentes distintas** — prueba la pieza clave de la Parte 2: el `boolean` distingue fusión real de redundante, y el conteo de componentes baja a 2.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`Point3DVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`ConnectionVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`CircuitConnectorModel`**: inmutable: los pares ordenados son `final`; cada conexion crea un `UnionFind` local y nuevo, asi que el modelo nunca cambia su propio estado (por eso las dos partes pueden compartirlo).
- **`CircuitState`**: inmutable: toma una foto de los tamanos de los circuitos en el constructor y solo expone consultas (`topThreeProduct`).
- **`PointParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`PlaygroundSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`CircuitMetricPart1`**: sin estado: calcula con variables locales.
- **`CircuitMetricPart2`**: sin estado: calcula con variables locales.
- **`CircuitMetricInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables (a proposito)**
- **`UnionFind`**: muta: es una estructura de datos cuyos arrays (`parent`, `size`) y nº de componentes cambian con cada `union`. Mutable por naturaleza; eso si, vive encapsulada y cada parte usa una instancia nueva, asi que la mutacion no se filtra fuera.
## Detalles del código a destacar
- **Distancia al cuadrado, no la raíz:** ordena igual (la raíz es monótona) y se queda en
  `long` exacto, evitando `double` y errores de redondeo.
- **Pares ordenados UNA sola vez (DRY):** las dos partes reutilizan la misma lista ordenada
  de parejas; no se recalcula.
- **`union` devuelve `boolean`:** así se cuentan solo las **fusiones reales**, clave para
  detectar la "última conexión" de la Parte 2.
- **Cast a `long` antes de multiplicar las X:** el producto puede superar `int`.
- **`UnionFind` solo conoce índices `int`:** no sabe nada de `Point3DVO` → desacoplado y
  reutilizable.
