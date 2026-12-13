package com.example.game3231102.Game.manager

import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.Level

/**
 * Define los niveles y decide cuándo se avanza (HU-07 T02 y T03).
 * Cada nivel es más difícil: enemigos más rápidos, más frecuentes y más variados (T04 y T05).
 */
class LevelManager(
    val levels: List<Level> = DEFAULT_LEVELS
) {
    init {
        require(levels.isNotEmpty()) { "Debe existir al menos un nivel" }
    }

    val lastLevel: Int get() = levels.last().number

    /** Configuración del nivel indicado (si se pasa del último, devuelve el último). */
    fun levelConfig(number: Int): Level =
        levels.firstOrNull { it.number == number } ?: levels.last()

    /** El jugador alcanzó la puntuación necesaria para superar el nivel (T03). */
    fun isLevelCompleted(level: Int, score: Int): Boolean =
        score >= levelConfig(level).scoreToComplete

    fun isLastLevel(level: Int): Boolean = level >= lastLevel

    companion object {
        val DEFAULT_LEVELS = listOf(
            Level(
                number = 1,
                enemySpeedMultiplier = 1.0f,
                spawnIntervalMs = 1500L,
                scoreToComplete = 150,
                spawnTable = mapOf(EnemyType.BASIC to 70, EnemyType.FAST to 15, EnemyType.ZIGZAG to 15)
            ),
            Level(
                number = 2,
                enemySpeedMultiplier = 1.25f,
                spawnIntervalMs = 1200L,
                scoreToComplete = 450,
                spawnTable = mapOf(
                    EnemyType.BASIC to 40, EnemyType.FAST to 20, EnemyType.TANK to 15,
                    EnemyType.ZIGZAG to 15, EnemyType.CHASER to 10
                )
            ),
            Level(
                number = 3,
                enemySpeedMultiplier = 1.5f,
                spawnIntervalMs = 900L,
                scoreToComplete = 900,
                spawnTable = mapOf(
                    EnemyType.BASIC to 25, EnemyType.FAST to 25, EnemyType.TANK to 20,
                    EnemyType.ZIGZAG to 15, EnemyType.CHASER to 15
                )
            )
        )
    }
}
