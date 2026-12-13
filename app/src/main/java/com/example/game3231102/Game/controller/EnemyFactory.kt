package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.EnemyType
import kotlin.random.Random

/**
 * Centraliza la creación de enemigos (HU-06 T08) y decide qué tipo aparece
 * según una tabla de probabilidades (HU-06 T09). Desde la HU-07 cada nivel
 * entrega su propia tabla y un multiplicador de velocidad.
 *
 * @param spawnTable si se indica, se usa SIEMPRE esta tabla (útil en pruebas);
 *                   si es null, se usa la tabla del nivel.
 */
class EnemyFactory(
    private val random: Random = Random.Default,
    private val spawnTable: Map<EnemyType, Int>? = null
) {

    /** Crea un enemigo del tipo indicado arriba de la pantalla, siempre dentro del ancho. */
    fun create(type: EnemyType, canvasWidth: Float, speedMultiplier: Float = 1f): Enemy {
        val maxX = (canvasWidth - type.width).coerceAtLeast(0f)
        val direction = if (random.nextBoolean()) 1f else -1f
        return Enemy(
            x = random.nextFloat() * maxX,
            y = 0f,
            type = type,
            speed = type.speed * speedMultiplier,
            vx = type.horizontalSpeed * speedMultiplier * direction
        )
    }

    /** Elige un tipo al azar respetando los pesos y lo crea. */
    fun createRandom(
        canvasWidth: Float,
        levelTable: Map<EnemyType, Int> = DEFAULT_SPAWN_TABLE,
        speedMultiplier: Float = 1f
    ): Enemy = create(randomType(levelTable), canvasWidth, speedMultiplier)

    fun randomType(levelTable: Map<EnemyType, Int> = DEFAULT_SPAWN_TABLE): EnemyType {
        val entries = (spawnTable ?: levelTable).filterValues { it > 0 }
        require(entries.isNotEmpty()) { "La tabla de aparición no puede estar vacía" }
        var roll = random.nextInt(entries.values.sum())
        for ((type, weight) in entries) {
            if (roll < weight) return type
            roll -= weight
        }
        return entries.keys.last()
    }

    companion object {
        /** Pesos por defecto: de cada 100 enemigos, ~40 básicos, ~20 rápidos, etc. */
        val DEFAULT_SPAWN_TABLE: Map<EnemyType, Int> = linkedMapOf(
            EnemyType.BASIC to 40,
            EnemyType.FAST to 20,
            EnemyType.TANK to 15,
            EnemyType.ZIGZAG to 15,
            EnemyType.CHASER to 10
        )
    }
}
