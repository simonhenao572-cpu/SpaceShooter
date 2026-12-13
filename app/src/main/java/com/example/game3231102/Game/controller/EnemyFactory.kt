package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.EnemyType
import kotlin.random.Random

/**
 * Centraliza la creación de enemigos (HU-06 T08) y decide qué tipo aparece
 * según una tabla de probabilidades (T09). La HU-07 cambia la tabla por nivel.
 */
class EnemyFactory(
    private val random: Random = Random.Default,
    var spawnTable: Map<EnemyType, Int> = DEFAULT_SPAWN_TABLE
) {

    /** Crea un enemigo del tipo indicado arriba de la pantalla, siempre dentro del ancho. */
    fun create(type: EnemyType, canvasWidth: Float): Enemy {
        val maxX = (canvasWidth - type.width).coerceAtLeast(0f)
        val direction = if (random.nextBoolean()) 1f else -1f
        return Enemy(
            x = random.nextFloat() * maxX,
            y = 0f,
            type = type,
            vx = type.horizontalSpeed * direction
        )
    }

    /** Elige un tipo al azar respetando los pesos de [spawnTable] y lo crea. */
    fun createRandom(canvasWidth: Float): Enemy = create(randomType(), canvasWidth)

    fun randomType(): EnemyType {
        val entries = spawnTable.filterValues { it > 0 }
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
