# HU-01 · Reestructuración y arquitectura del videojuego

## T01 · Análisis del código original

| Clase | Responsabilidad original | Problema encontrado |
|---|---|---|
| `MainActivity` | Inicia la app con Jetpack Compose y muestra `GameScreen`. | Tenía código de plantilla sin usar (`Greeting`, `GreetingPreview`). |
| `GameScreen` | Guardaba el jugador, los enemigos y el tamaño del Canvas; generaba enemigos; los movía; los filtraba; posicionaba la nave. | Concentraba **toda** la lógica del juego. Cualquier funcionalidad nueva (disparos, colisiones, puntos) iba a terminar ahí también. |
| `GameCanvas` | Dibujaba fondo, nave y enemigos y detectaba el arrastre. | Tamaños de la nave repetidos (60 × 50). `pointerInput(player)` reiniciaba la detección del gesto cada vez que la nave se movía. |
| `PlayerController` | Limitaba la nave al área de juego. | Tamaño de la nave repetido dentro del método. |
| `EnemyController` | Movía un enemigo hacia abajo. | La creación de enemigos y la regla de “salió de la pantalla” estaban en `GameScreen`. |
| `Player` / `Enemy` | Modelos de datos. | `Player` no tenía ancho ni alto (se necesitan para las colisiones). `Enemy` tenía un import sin usar. |

### Diagrama de componentes (antes)

```mermaid
flowchart TD
    MA[MainActivity] --> GS[GameScreen<br/>estado + generación + movimiento + filtrado]
    GS --> GC[GameCanvas<br/>dibujo + gestos]
    GS --> PC[PlayerController]
    GS --> EC[EnemyController]
    GS --> P[Player]
    GS --> E[Enemy]
```

## T02 · Organización de paquetes

```
com.example.game3231102
├── MainActivity.kt
├── Game
│   ├── model        → Player, Enemy, GameState, GameStatus
│   ├── controller   → PlayerController, EnemyController
│   ├── manager      → GameManager
│   ├── ui           → GameScreen, GameCanvas
│   └── utils        → GameConstants
└── ui.theme         → Color, Theme, Type (tema de Compose)
```

Los paquetes `audio` (HU-11) y `data` (HU-12) se crearán cuando se necesiten, como pide la tarea T02 (“según las necesidades reales del proyecto”).

### Diagrama de paquetes (después)

```mermaid
flowchart LR
    subgraph ui
        GS[GameScreen]
        GC[GameCanvas]
    end
    subgraph manager
        GM[GameManager]
    end
    subgraph controller
        PC[PlayerController]
        EC[EnemyController]
    end
    subgraph model
        ST[GameState]
        STS[GameStatus]
        P[Player]
        E[Enemy]
    end
    subgraph utils
        K[GameConstants]
    end
    MA[MainActivity] --> GS
    GS --> GM
    GS --> GC
    GC --> ST
    GM --> PC
    GM --> EC
    GM --> ST
    ST --> P
    ST --> E
    ST --> STS
    GM --> K
    PC --> P
    EC --> E
```

## Responsabilidad de cada clase (T07)

| Clase | Paquete | Responsabilidad |
|---|---|---|
| `MainActivity` | raíz | Punto de entrada. Solo aplica el tema y muestra `GameScreen`. |
| `GameScreen` | `ui` | Conecta la interfaz con `GameManager`: crea el bucle del juego y pasa los eventos (tamaño de pantalla, arrastre). No tiene lógica del juego. |
| `GameCanvas` | `ui` | Dibuja el `GameState` que recibe (fondo, nave y enemigos) y reporta los gestos. |
| `GameManager` | `manager` | Coordina la partida: posiciona la nave, procesa el arrastre, mueve y genera enemigos en cada frame. Expone el estado observable. |
| `PlayerController` | `controller` | Reglas de movimiento de la nave y límites del escenario. |
| `EnemyController` | `controller` | Crea enemigos en una posición aleatoria válida, los mueve y decide cuándo salieron de la pantalla. |
| `GameState` | `model` | Toda la información de la partida: tamaño del área, jugador, enemigos, puntuación, vidas y estado. |
| `GameStatus` | `model` | Estado general de la partida (por ahora `PLAYING`; la HU-04 agrega los demás). |
| `Player`, `Enemy` | `model` | Datos de posición y tamaño de la nave y de cada enemigo. |
| `GameConstants` | `utils` | Todos los valores de configuración (tamaños, velocidades, tiempos). |

## T06 · Estado observable con Compose

- `GameManager.state` es un `mutableStateOf(GameState())`. Compose “se suscribe” a esa variable cuando `GameScreen` la lee.
- `GameState` es una `data class` inmutable: cada cambio crea una copia con `copy(...)` y la asigna a `state`. Al cambiar la referencia, Compose vuelve a dibujar `GameCanvas`.
- El `setter` de `state` es privado: solo `GameManager` puede modificar la partida.
- `GameManager` se guarda con `remember { }` para que no se cree de nuevo en cada recomposición.

## Flujo de un frame

```mermaid
sequenceDiagram
    participant L as Bucle (LaunchedEffect)
    participant GM as GameManager
    participant EC as EnemyController
    participant C as Compose / GameCanvas
    L->>GM: update(30 ms)
    GM->>EC: moveEnemy / isOutOfScreen / createEnemy
    GM->>GM: state = state.copy(enemies = ...)
    GM-->>C: el estado cambió
    C->>C: vuelve a dibujar
```
