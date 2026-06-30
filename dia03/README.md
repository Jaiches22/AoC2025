# Advent of Code 2025 - Day 3: Lobby (baterías y joltage)

Proyecto **Maven** con la solución del **Día 3**. Cada línea es un banco de baterías
(dígitos 1-9). Hay que activar exactamente K baterías **sin reordenarlas** para formar
el mayor número posible, y sumar esos máximos.

## Qué pide el ejercicio
- **Parte 1:** en cada banco, elegir **2 baterías** (sin cambiar el orden) que formen el
  mayor número de 2 cifras; sumar ese máximo en todos los bancos.
- **Parte 2:** lo mismo pero eligiendo **12 baterías** por banco (mayor número de 12
  cifras), y sumar.

## El ejemplo paso a paso
Cada línea es un banco; cada dígito (1–9) es el voltaje de una batería. Hay que encender algunas **sin reordenarlas** para formar el mayor número posible. El ejemplo oficial:
```
987654321111111
811111111111119
234234234234278
818181911112111
```

**Parte 1** — encender exactamente **2** baterías por banco (mayor número de 2 dígitos respetando el orden):
```
987654321111111 -> 98
811111111111119 -> 89
234234234234278 -> 78
818181911112111 -> 92
```
Suma total `98 + 89 + 78 + 92`:
```
357
```

**Parte 2** — encender exactamente **12** baterías por banco (12 dígitos):
```
987654321111111 -> 987654321111
811111111111119 -> 811111111119
234234234234278 -> 434234234278
818181911112111 -> 888911112111
```
Suma total:
```
3121910778619
```

## Resultados
- Ejemplo del enunciado: Parte 1 (K=2) = `357`.
- Resultado real: Parte 1 = `17095`, Parte 2 = `168794698570517`.

## El algoritmo (breve)
**Greedy** que elige K dígitos de izquierda a derecha sin reordenar. Para cada dígito
del resultado se busca el **máximo dentro de una ventana** que llega hasta
`n - (K - elegidos - 1)`; ese límite reserva sitio para los dígitos que faltan. Se coge
el mayor (el más a la izquierda si hay empate) y se avanza. Ejemplo:
`818181911112111` con K=2 → la `9` es el máximo de la ventana, pero después solo quedan
dígitos pequeños, así que el segundo es `2` → **92** (no 98).

## Las clases y cómo se conectan
- **`Main`** *(Composition Root)*: lee el input, parsea y ejecuta el solver por cada parte.
- **`BankParser`** *(Parser)*: convierte cada línea en un `BatteryBankModel`. Solo parsea, no calcula.
- **`BatteryBankModel`** *(Modelo, `record`)*: guarda los dígitos de un banco y expone el
  algoritmo `maxJoltage(K)` (greedy con ventana). Es un `record` por inmutabilidad, pero
  su rol es Modelo porque encapsula un algoritmo de dominio.
- **`BatterySelectorInterface`** *(Strategy)*: el contrato `maxJoltage(bank)`.
- **`BatterySelectorPart1`** / **`BatterySelectorPart2`** *(ConcreteStrategy)*: fijan
  K=2 / K=12 y llaman al algoritmo del banco.
- **`JoltageSolver`** *(Context)*: suma el joltage de todos los bancos usando la estrategia.

**Flujo:** `Main` → `BankParser` produce `List<BatteryBankModel>` → `Main` crea `JoltageSolver` con una estrategia `BatterySelectorInterface` (`BatterySelectorPart1` o `BatterySelectorPart2`) → el solver pide a cada `BatteryBankModel` su máximo (vía la estrategia, que fija K) y suma. La estrategia decide *cuántas* baterías; el banco sabe *cómo* elegirlas.

## Diseño y Arquitectura

### 1. Fundamentos de diseño aplicados
- **Alta cohesión** *(los elementos de una clase van juntos, enfocados en una sola tarea)*: el banco encapsula su algoritmo; el parser solo parsea; el solver solo
  suma.
- **Bajo acoplamiento** *(las clases dependen poco entre sí, un cambio no arrastra a las demás)*: `JoltageSolver` depende de la interfaz del selector, no de las
  concretas.
- **Modularidad** *(el sistema se divide en piezas independientes e intercambiables)*: lo común en el paquete base; K=2 y K=12 en `a`/`b`.
- **Código expresivo** *(nombres claros que se explican solos, sin comentarios de más)*: `JoltageSolver`, `maxJoltage`, `BatterySelectorPart2`.
- **Abstracción** *(esconder los detalles complejos tras una interfaz simple)*: la interfaz oculta qué K aplica cada parte.

### 2. Principios SOLID
- **SRP** *(una clase, una sola razón para cambiar)*: `BankParser`, `BatteryBankModel` (dígitos + greedy), `BatterySelectorPart1`/
  `Part2`, `JoltageSolver`.
- **OCP** *(abierto a extensión, cerrado a modificación: añadir sin tocar lo que ya funciona)*: la Parte 2 añade una clase nueva; nada más se toca.
- **LSP** *(un subtipo puede sustituir a su tipo base sin romper el programa)*: las dos estrategias son sustituibles vía la interfaz.
- **ISP** *(interfaces pequeñas; no obligar a implementar lo que no se usa)*: `BatterySelectorInterface` tiene un único método.
- **DIP** *(depender de abstracciones, no de implementaciones concretas)*: `JoltageSolver` depende de la abstracción.

### 3. Otros principios y leyes aplicados
- **DRY** *(no repetir conocimiento: cada cosa definida una sola vez)*: el greedy se escribe **una sola vez** en `BatteryBankModel`; `Part1` y `Part2`
  solo cambian K (no duplican el algoritmo). Es el ejemplo de DRY más claro del proyecto.
- **YAGNI** *(no añadas lo que no necesitas ahora)*: no se prueban todas las combinaciones ni se monta nada que el problema no
  necesite; el greedy basta.
- **Composición sobre herencia (COI)** *(tener el objeto como propiedad en vez de heredar de él)*: el solver compone la estrategia; las partes no
  heredan entre sí.
- **Ley de Demeter** *(habla solo con tus vecinos directos; "no aceptes caramelos de extraños")*: el solver pide a cada banco su resultado a través de la estrategia,
  sin hurgar en sus dígitos.
- **Diseño por contrato / mínimo compromiso** *(cada pieza cumple un contrato claro y expone solo lo necesario)*: la interfaz expone solo `maxJoltage`; el
  `record` es inmutable (**mínima sorpresa**).
- **Inyección de dependencias** *(las dependencias se reciben desde fuera (constructor), no se crean dentro)*: el selector se inyecta por el constructor.
- **Convención sobre configuración (CoC)** *(seguir convenciones estándar para no configurar de más)*: estructura Maven estándar e input en
  `resources`.

### 4. Patrón Strategy (roles)
- **Context** *(la clase que usa una estrategia sin saber cuál es en concreto)*: `JoltageSolver` — suma el joltage de todos los bancos.
- **Strategy (interfaz)** *(el contrato común de las estrategias intercambiables)*: `BatterySelectorInterface` — el contrato `maxJoltage(bank)`.
- **ConcreteStrategy** *(cada implementación concreta del algoritmo)*: `BatterySelectorPart1` (2 baterías) y `BatterySelectorPart2` (12).

### 5. Diagrama de Arquitectura
```mermaid
classDiagram
    class Main { +main() void$ }
    class JoltageSolver { -selector: BatterySelectorInterface +solve(banks) long }
    class BatterySelectorInterface { <<Interface>> +maxJoltage(bank) long }
    class BatterySelectorPart1 { +maxJoltage(bank) long }
    class BatterySelectorPart2 { +maxJoltage(bank) long }
    class BatteryBankModel { <<Record>> +digits() String +maxJoltage(batteries) long }
    class BankParser { +parse(lines) List~BatteryBankModel~ }

    Main ..> BankParser : usa
    Main ..> JoltageSolver : usa
    Main ..> BatterySelectorPart1 : instancia
    Main ..> BatterySelectorPart2 : instancia
    JoltageSolver --> BatterySelectorInterface : depende de
    BatterySelectorPart1 ..|> BatterySelectorInterface : implementa
    BatterySelectorPart2 ..|> BatterySelectorInterface : implementa
    BatterySelectorPart1 ..> BatteryBankModel : usa
    BatterySelectorPart2 ..> BatteryBankModel : usa
    BankParser ..> BatteryBankModel : crea
```

### 6. Estructura del Proyecto (Maven)
```
dia03/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── software/aoc/day03/
    │   │       ├── BatterySelectorInterface.java  ← común (Strategy)
    │   │       ├── BatteryBankModel.java           ← común (Modelo)
    │   │       ├── BankParser.java                 ← común (Parser)
    │   │       ├── JoltageSolver.java              ← común (Context/orquestador)
    │   │       ├── Main.java                        ← común (Composition Root)
    │   │       ├── a/
    │   │       │   └── BatterySelectorPart1.java    ← EXCLUSIVO Parte 1
    │   │       └── b/
    │   │           └── BatterySelectorPart2.java    ← EXCLUSIVO Parte 2
    │   └── resources/
    │       └── input.txt
    └── test/
        └── java/
            └── software/aoc/day03/
                └── Day03Test.java
```
Las clases **comunes** viven en el paquete base `software.aoc.day03`; lo **exclusivo** de cada parte
en `software.aoc.day03.a` y `software.aoc.day03.b`.

## Fundamentos, principios y patrones NO aplicados (y por qué)
- **Factory Method** *(un método estático encapsula la creación en vez del constructor)*: no se usa. `Main` cablea con `new`; con dos estrategias sobra (YAGNI).
- **Singleton** *(garantiza una única instancia global de una clase)*: no hay recurso global único.
- **Iterator (explícito)** *(recorrer una colección sin exponer su estructura interna)*: no se implementa; se itera con streams.
- **Adapter** *(envuelve una clase externa para que encaje con tu interfaz)*: no hay librería externa que adaptar.
- **Decorator** *(añade funciones a un objeto envolviéndolo, sin tocar su clase)*: no hay responsabilidades que componer dinámicamente.
- **Observer** *(cuando un objeto cambia, avisa automáticamente a sus suscriptores; relación uno-a-muchos)*: no hay notificación uno-a-muchos.
- **Command** *(encapsula una petición como objeto, para poder encolarla o deshacerla)*: no hay peticiones que encolar/deshacer.
- **Herencia entre las partes:** `Part2` no hereda de `Part1`; solo cambian de K →
  composición sobre herencia.

## Tests
Estrategia de prueba en **dos niveles**: (1) *aceptacion* — cada parte sobre el ejemplo del enunciado, comparando con el valor conocido; (2) *unitario* — el comportamiento aislado de modelos, VO y ayudantes, incluidos casos límite. Los fixtures son pequenos y el resultado esperado se justifica en un comentario, asi los tests son deterministas y faciles de defender.

`Day03Test`:
- **Parte 1 sobre el ejemplo (= 357)** — valida la suma de joltages con K=2.
- **Parte 2 sobre el ejemplo con K=12 (= 3121910778619)** — valida la suma de la Parte 2 a traves del solver, no solo el greedy aislado; obliga a usar `long`.
- **Greedy K=2: 987654321111111 -> 98** — el caso fácil: los dos primeros digitos ya son los mayores.
- **Greedy K=2 (trampa): 818181911112111 -> 92** — caso trampa: coger la primera 9 dejaria solo digitos pequenos detras; comprueba que el greedy elige la ventana correcta.
- **Greedy K=3: 987654321111111 -> 987** — confirma que conserva el orden al elegir mas digitos.

## Inmutabilidad de las clases
Una clase es **inmutable** si su estado no cambia tras crearse (campos `final`, sin setters, copia defensiva de colecciones). Aplico inmutabilidad a los *datos* y la evito solo donde el dominio es un *proceso con estado que evoluciona*.

**Inmutables / sin estado mutable**
- **`BatteryBankModel`**: `record`: modelo inmutable; solo calcula el maximo joltage sobre sus digitos, nunca cambia.
- **`BankParser`**: sin estado: construye estructuras locales y las devuelve; no guarda nada entre llamadas.
- **`JoltageSolver`**: sin estado mutable: solo guarda una referencia `final` a la estrategia inyectada; no calcula sobre estado propio.
- **`BatterySelectorPart1`**: sin estado: calcula con variables locales.
- **`BatterySelectorPart2`**: sin estado: calcula con variables locales.
- **`BatterySelectorInterface`**: no tiene estado: es solo un contrato (interfaz).
- **`Main`**: composition root: solo cablea con `new` y lanza; sin estado propio.

**Mutables:** ninguna. Todas las clases de este dia son inmutables o sin estado, porque el problema se resuelve sin estado que evolucione (cada parte calcula y devuelve un valor).
## Detalles del código a destacar
- **Es un algoritmo greedy (goloso):** maximizar el dígito más a la izquierda (dejando
  sitio para el resto) garantiza el mayor número, porque las posiciones de la izquierda
  pesan más. No hace falta probar todas las combinaciones.
- **La ventana es la clave:** sin ella, coger "los K dígitos más grandes" podría romper
  el orden o dejarte sin dígitos para completar K.
- **El algoritmo vive en `BatteryBankModel`** (no en un helper externo): opera sobre los
  dígitos que el propio banco contiene. La Parte 1 y la Parte 2 reutilizan el mismo
  método cambiando solo K.
- **`long`, no `int`:** con K=12 el número tiene 12 cifras y la suma total llega a
  ~1,7 × 10¹⁴, fuera del rango de `int`.
