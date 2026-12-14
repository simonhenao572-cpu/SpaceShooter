# Space Shooter

Videojuego Android desarrollado en **Kotlin con Jetpack Compose** como proyecto final.
La inteligencia artificial (Claude, de Anthropic) se usó como herramienta de apoyo al desarrollo;
las evidencias de su uso están en cada Issue.

## Cómo ejecutarlo

1. Abrir la carpeta del proyecto en Android Studio.
2. Esperar a que termine la sincronización de Gradle.
3. Elegir un emulador (o un teléfono) y pulsar **Run ▶**.

Pruebas:
- **Unitarias** (`app/src/test`): clic derecho en la carpeta `test` → *Run Tests*, o el ▶ de cada clase.
- **De interfaz y persistencia** (`app/src/androidTest`): se ejecutan en el emulador.

## Cómo se juega

- Arrastra el dedo para mover la nave. **DISPARAR** dispara y **AUTO** dispara solo.
- Alcanza la meta de puntos para subir de nivel (3 niveles).
- Tras el nivel 3 aparece el **jefe final**: dispárale al núcleo amarillo (daño ×3).
- Recoge las mejoras que sueltan algunos enemigos: x2, escudo, disparo rápido y vida extra.

## Historias de usuario

| HU | Descripción | Issue |
|---|---|---|
| HU-01 | Reestructuración y arquitectura | #1 |
| HU-02 | Sistema de disparos | #2 |
| HU-03 | Sistema de colisiones | #3 |
| HU-04 | Vidas y estados del juego | #4 |
| HU-05 | Puntuación y récords | #5 |
| HU-06 | Enemigos con diferentes comportamientos | #6 |
| HU-07 | Niveles y dificultad progresiva | #7 |
| HU-08 | Power-Ups y mejoras | #8 |
| HU-09 | Jefe final | #9 |
| HU-10 | Interfaz gráfica y experiencia de usuario | #10 |
| HU-11 | Efectos visuales y sonoros | #11 |
| HU-12 | Persistencia y estadísticas | #12 |

Cada Issue contiene: prompt utilizado, respuesta de la IA, cambios en el código,
modificaciones hechas a la propuesta, explicación de la solución y evidencias de pruebas.
Las capturas están en [`docs/evidencias`](docs/evidencias).

## Arquitectura

```
com.example.game3231102
├── MainActivity.kt
└── Game
    ├── model       Datos: Player, Enemy, EnemyType, Bullet, Boss, PowerUp, Explosion,
    │               Star, Level, Score, GameRecord, GameState, GameStatus, GameEvent
    ├── controller  Reglas: Player/Enemy/Bullet/Collision/Score/PowerUp/Boss/Starfield
    │               Controller y EnemyFactory
    ├── manager     GameManager (coordina la partida) y LevelManager (niveles)
    ├── data        RecordRepository (DataStore), RecordCodec, StatsCalculator
    ├── audio       SoundSynth (genera sonidos) y SoundManager (los reproduce)
    ├── ui          GameScreen, GameCanvas, Hud, MenuScreens, GameOverlays
    └── utils       GameConstants
```

- `GameState` es inmutable: cada frame `GameManager` crea uno nuevo y Compose redibuja.
- La lógica (`model`, `controller`, `manager`) no depende de Android, así que se prueba con pruebas unitarias.
- Más detalle y diagramas en [`docs/HU-01-arquitectura.md`](docs/HU-01-arquitectura.md).
