package com.example.game3231102.Game.model

/**
 * Configuración de un nivel (HU-07 T01).
 *
 * @param number número del nivel (1, 2, 3...).
 * @param enemySpeedMultiplier multiplica la velocidad de los enemigos nuevos.
 * @param spawnIntervalMs cada cuánto aparece un enemigo.
 * @param scoreToComplete puntuación total necesaria para superar el nivel.
 * @param spawnTable probabilidad de cada tipo de enemigo en este nivel.
 */
data class Level(
    val number: Int,
    val enemySpeedMultiplier: Float,
    val spawnIntervalMs: Long,
    val scoreToComplete: Int,
    val spawnTable: Map<EnemyType, Int>
)
