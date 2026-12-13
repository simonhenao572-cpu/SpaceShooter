package com.example.game3231102.Game.model

/**
 * Estados posibles de la partida (HU-04 T01).
 */
enum class GameStatus {
    /** Pantalla inicial, la partida no ha empezado. */
    MENU,

    /** Se está jugando: el bucle mueve objetos y detecta colisiones. */
    PLAYING,

    /** Partida detenida temporalmente. */
    PAUSED,

    /** El jugador perdió todas sus vidas. */
    GAME_OVER,

    /** Se cumplió la condición para ganar. */
    VICTORY
}
