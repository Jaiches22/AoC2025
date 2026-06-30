# Advent of Code 2025 - Day 11: Reactor (conteo de caminos)

Proyecto **Maven** con la solución del **Día 11**. El input es un grafo dirigido
(`origen: destino1 destino2 ...`); hay que contar caminos entre dos nodos.

## Qué pide el ejercicio
- **Parte 1:** contar **cuántos caminos distintos** hay desde el nodo `you` hasta `out`.
- **Parte 2:** contar los caminos desde `svr` hasta `out` que pasen **obligatoriamente por
  ciertos nodos** (`dac` y `fft`).

## El ejemplo paso a paso
El input lista cada aparato y a qué otros manda su salida (los datos solo fluyen hacia adelante).

**Parte 1** — contar los caminos de `you` a `out`. El ejemplo:
```
aaa: you hhh
you: bbb ccc
bbb: ddd eee
ccc: ddd eee fff
ddd: ggg
eee: out
fff: out
ggg: out
hhh: ccc fff iii
iii: out
```
Hay 5 caminos (`you->bbb->ddd->ggg->out`, `you->bbb->eee->out`, ...):
```
5
```

**Parte 2** — contar los caminos de `svr` a `out` que pasen por **dac y fft a la vez**. Con este otro ejemplo:
```
svr: aaa bbb
aaa: fft
fft: ccc
bbb: tty
tty: ccc
ccc: ddd eee
ddd: hub
hub: fff
eee: dac
dac: fff
fff: ggg hhh
ggg: out
hhh: out
```
De los 8 caminos `svr->out`, solo 2 visitan dac y fft:
```
2
```

## Resultados
- Resultado real: Parte 1 = `615`, Parte 2 = `303012373210128`.

## El algoritmo (breve)
- **Parte 1 (DAG con memoización):** los caminos desde `X` = suma de los caminos desde
  cada vecino de `X` (y 1 si `X` es el destino). El memo **por nodo** lo hace O(V+E).
- **Parte 2 (nodos obligatorios):** cuenta solo los caminos que pasan por **todos** los
  obligatorios. La memoización usa un `PathStateVO` = (nodo actual, **obligatorios ya
  visitados**). Guardar solo los obligatorios (no el camino entero) baja el espacio de
  estados de O(2^V) a O(V × 2^R).

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: llama al parser e inyecta cada estrategia (la Parte 2,
  con sus obligatorios).
- **`DeviceGraphParser`** *(Parser)*: parsea las líneas, construye el grafo y lo entrega como `DeviceGraphModel`. Solo parsea, no calcula.
- **`DeviceGraphModel`** *(Modelo)*: guarda el grafo y solo permite consultarlo con `neighborsOf` (los vecinos de un nodo, o un conjunto vacío si no existe). Es inmutable: copia la adyacencia al construirse, así el grafo no se puede alterar después.
- **`PathCounterInterface`** *(Strategy)*: el contrato de "contar caminos" `countPaths(from, to)`.
- **`PathCounterPart1`** *(ConcreteStrategy)*: cuenta todos los caminos de `you` a `out`. **Algoritmo:** programación dinámica sobre un grafo dirigido con memoización.
- **`PathCounterPart2`** *(ConcreteStrategy)*: cuenta los caminos de `svr` a `out` que pasan por todos los nodos obligatorios (`dac` y `fft`). **Algoritmo:** la misma DP sobre un grafo dirigido, memoizada por estado (nodo + obligatorios visitados).
- **`PathStateVO`** *(Value Object)*: estado de memo de la Parte 2 (nodo + obligatorios
  visitados). La uso como clave porque el número de caminos válidos desde un nodo depende de qué obligatorios ya has visitado, no del camino entero. Guardando solo eso, la caché baja de O(2^V) a O(V·2^R) y vuelve a ser útil.
- **`ReactorSolver`** *(Context)*: recibe la estrategia por constructor y le delega el conteo. No calcula nada él mismo; su papel es desacoplar, depender solo de la abstracción.

**Flujo:** `Main` → `DeviceGraphParser` produce un `DeviceGraphModel` → `Main` crea `ReactorSolver` con una estrategia `PathCounterInterface`: `PathCounterPart1` (`you`→`out`) o `PathCounterPart2` (`svr`→`out`, obligatorios `{dac,fft}`) → cada contador recibe el `DeviceGraphModel` y le pregunta los vecinos; la Parte 2 memoiza por `PathStateVO` (nodo + obligatorios visitados).

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: el modelo guarda el grafo; cada contador, un algoritmo; el parser solo
  parsea.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: cada contador solo conoce el modelo del grafo y su propia lógica;
  no se acoplan entre sí ni con el solver.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: común en base; algoritmos (y `PathStateVO`) en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `ReactorSolver`, `countPaths`, `visitedRequired`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: `PathCounterInterface` oculta cómo cuenta cada parte; el `DeviceGraphModel`
  oculta la adyacencia interna tras `neighborsOf`.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `DeviceGraphParser`, `DeviceGraphModel`, `PathCounterPart1`/`Part2`,
  `PathStateVO`, `ReactorSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade clases nuevas; la Parte 1 no se toca.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos estrategias son sustituibles vía `PathCounterInterface` sin romper al solver.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `PathCounterInterface` es una interfaz pequeña y enfocada (un solo método).
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: el solver depende de la abstracción `PathCounterInterface`, no de las estrategias
  concretas.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: la representación del grafo y el acceso a vecinos están una vez en el modelo; las
  dos partes los reutilizan.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: la Parte 1 no arrastra la maquinaria de obligatorios; cada parte trae solo lo
  que necesita.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la estrategia; los contadores
  componen el grafo.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: los contadores piden vecinos al grafo por sus metodos publicos, sin tocar la
  adyacencia interna.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: interfaz minima; `DeviceGraphModel` y
  `PathStateVO` inmutables con copia defensiva (**mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: el grafo se inyecta en los contadores; el contador en el
  solver; los obligatorios en la Parte 2.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `ReactorSolver` — delega el conteo en la estrategia inyectada.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `PathCounterInterface` — el contrato `countPaths(from, to)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `PathCounterPart1` (DAG memoizado) y `PathCounterPart2` (nodos
  obligatorios).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class ReactorSolver { -counter: PathCounterInterface +solve(from, to) long }
    class PathCounterInterface { <<Interface>> +countPaths(from, to) long }
    class PathCounterPart1 { +countPaths(from, to) long }
    class PathCounterPart2 { +countPaths(from, to) long }
    class DeviceGraphModel { +neighborsOf(device) Set~String~ }
    class PathStateVO { <<Record>> +node() String +visitedRequired() Set~String~ }
    class DeviceGraphParser { +parse(lines) DeviceGraphModel }

    Main ..> DeviceGraphParser : usa
    Main ..> ReactorSolver : usa
    Main ..> PathCounterPart1 : instancia
    Main ..> PathCounterPart2 : instancia
    ReactorSolver --> PathCounterInterface : depende de
    PathCounterPart1 ..|> PathCounterInterface : implementa
    PathCounterPart2 ..|> PathCounterInterface : implementa
    PathCounterPart1 --> DeviceGraphModel : usa
    PathCounterPart2 --> DeviceGraphModel : usa
    PathCounterPart2 ..> PathStateVO : usa
    DeviceGraphParser ..> DeviceGraphModel : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia11/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day11/
    │   │       ├── DeviceGraphModel.java          ← común (Modelo)
    │   │       ├── DeviceGraphParser.java         ← común (Parser)
    │   │       ├── PathCounterInterface.java      ← común (Strategy)
    │   │       ├── ReactorSolver.java             ← común (Context/orquestador)
    │   │       ├── Main.java                       ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── PathCounterPart1.java       ← EXCLUSIVO Parte 1 (DAG memoizado)
    │   │       └── b/
    │   │           ├── PathCounterPart2.java       ← EXCLUSIVO Parte 2 (nodos obligatorios)
    │   │           └── PathStateVO.java            ← EXCLUSIVO Parte 2 (estado de memo)
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day11/
                └── Day11Test.java
```
Las clases **comunes** (la interfaz de las partes, el modelo, el parser, el solver) viven en
`software.aoc.day11`; lo **exclusivo** de cada parte en `software.aoc.day11.a` y `software.aoc.day11.b` (incluido `PathStateVO`,
que solo usa la Parte 2).

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se recorre el grafo con estructuras estándar.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las partes:** comparten la interfaz → composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day11Test`:
- **Parte 1: caminos you->out = 2** — valida el conteo de caminos en el DAG con memoización.
- **Parte 2: caminos svr->out pasando por dac y fft = 1** — valida el conteo restringido a los nodos obligatorios.
- **Parte 2: si falta un obligatorio, no cuenta (= 0)** — prueba el corazon de la Parte 2: un camino que no visita todos los obligatorios no suma.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`PathStateVO`**: `record`: es un dato puro; el compilador hace sus campos `final` y no genera setters.
- **`DeviceGraphModel`**: inmutable: la adyacencia se guarda como `unmodifiableMap` con copia defensiva, asi que el grafo no se puede alterar tras construirse.
- **`DeviceGraphParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`ReactorSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`PathCounterPart1`**: tiene un campo `memo` (caché de memoización) que se llena durante el cálculo, así que **no es del todo sin estado**: es un objeto de un solo uso (se crea, se llama una vez y se descarta). La caché no cambia el resultado lógico, solo lo acelera; la referencia es `final` y no se expone fuera.
- **`PathCounterPart2`**: igual que la Parte 1, con un campo `memo` (clave `PathStateVO`). Estrategia de un solo uso: su estado es una caché interna, no datos del dominio.
- **`PathCounterInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **Memoización por nodo (Parte 1):** sin ella, contar caminos sería exponencial.
- **El `PathStateVO` es la clave de la Parte 2:** la cache no puede depender del camino
  completo (2^V estados); al quedarnos solo con qué **obligatorios** se han visitado, vuelve
  a ser útil. Es el punto más fuerte para la defensa.
- **Los nodos obligatorios se INYECTAN:** `dac`/`fft` no están hardcodeados; se pasan al
  constructor de la Parte 2 (OCP).
- **`long`:** la Parte 2 real da ~3 × 10¹⁴, fuera de `int`.
