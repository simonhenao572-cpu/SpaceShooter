package com.example.game3231102.Game.model

/**
 * Cosas importantes que pasan en la partida (HU-11).
 * GameManager las anota y la interfaz las usa para reproducir sonidos,
 * sin que la lógica del juego dependa de Android.
 */
enum class GameEvent {
    SHOT,
    ENEMY_HIT,
    EXPLOSION,
    POWER_UP,
    PLAYER_HIT,
    LEVEL_UP,
    BOSS_APPEARS,
    BOSS_DEFEATED,
    GAME_OVER,
    VICTORY
}
