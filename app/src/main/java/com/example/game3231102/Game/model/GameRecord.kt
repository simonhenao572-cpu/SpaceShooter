package com.example.game3231102.Game.model

/**
 * Resultado de una partida terminada (HU-12 T02).
 *
 * @param dateMillis fecha y hora en que terminó (milisegundos desde 1970).
 * @param durationMs cuánto duró la partida jugando (sin contar pausas).
 */
data class GameRecord(
    val dateMillis: Long,
    val score: Int,
    val level: Int,
    val enemiesDestroyed: Int,
    val durationMs: Long,
    val victory: Boolean
)

/** Estadísticas calculadas a partir del historial (HU-12 T06). */
data class GameStats(
    val gamesPlayed: Int = 0,
    val bestScore: Int = 0,
    val maxLevel: Int = 0,
    val totalEnemies: Int = 0,
    val victories: Int = 0,
    val totalPlayTimeMs: Long = 0L
)
