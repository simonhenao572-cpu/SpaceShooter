package com.example.game3231102.Game.data

import com.example.game3231102.Game.model.GameRecord
import com.example.game3231102.Game.model.GameStats

/**
 * Cálculos sobre el historial (HU-12 T05, T06 y T07).
 */
object StatsCalculator {

    fun stats(records: List<GameRecord>): GameStats = GameStats(
        gamesPlayed = records.size,
        bestScore = records.maxOfOrNull { it.score } ?: 0,
        maxLevel = records.maxOfOrNull { it.level } ?: 0,
        totalEnemies = records.sumOf { it.enemiesDestroyed },
        victories = records.count { it.victory },
        totalPlayTimeMs = records.sumOf { it.durationMs }
    )

    /** Clasificación: de mayor a menor puntuación; si empatan, la más antigua primero (T07). */
    fun ranking(records: List<GameRecord>, size: Int = 10): List<GameRecord> =
        records.sortedWith(compareByDescending<GameRecord> { it.score }.thenBy { it.dateMillis })
            .take(size)

    /** Historial: las partidas más recientes primero (T05). */
    fun history(records: List<GameRecord>, size: Int = 10): List<GameRecord> =
        records.sortedByDescending { it.dateMillis }.take(size)
}
