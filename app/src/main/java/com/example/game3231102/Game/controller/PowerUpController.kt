package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.PowerUp
import com.example.game3231102.Game.model.PowerUpType
import kotlin.random.Random

/**
 * Reglas de los Power-Ups: cuándo aparecen, cómo caen y cuánto duran sus efectos.
 *
 * @param dropChance probabilidad (0 a 1) de que un enemigo destruido suelte una mejora.
 * @param allowedTypes tipos que pueden aparecer (por defecto todos).
 */
class PowerUpController(
    private val random: Random = Random.Default,
    private val dropChance: Float = DEFAULT_DROP_CHANCE,
    private val allowedTypes: List<PowerUpType> = PowerUpType.values().toList()
) {

    /** Al destruir un enemigo, a veces suelta una mejora en su posición (T03). */
    fun maybeDrop(enemy: Enemy, canvasWidth: Float): PowerUp? {
        if (random.nextFloat() >= dropChance) return null
        val type = allowedTypes[random.nextInt(allowedTypes.size)]
        val x = (enemy.x + enemy.width / 2f - PowerUp.SIZE / 2f)
            .coerceIn(0f, (canvasWidth - PowerUp.SIZE).coerceAtLeast(0f))
        return PowerUp(x = x, y = enemy.y, type = type)
    }

    /** La mejora cae despacio. */
    fun move(powerUp: PowerUp): PowerUp = powerUp.copy(y = powerUp.y + powerUp.speed)

    fun isOutOfScreen(powerUp: PowerUp, canvasHeight: Float): Boolean = powerUp.y >= canvasHeight

    /** Resta el tiempo transcurrido a cada efecto y quita los que terminaron (T06). */
    fun tick(effects: Map<PowerUpType, Long>, elapsedMs: Long): Map<PowerUpType, Long> =
        effects.mapValues { (_, remaining) -> remaining - elapsedMs }
            .filterValues { it > 0L }

    /** Activa (o renueva) un efecto con duración. */
    fun activate(effects: Map<PowerUpType, Long>, type: PowerUpType): Map<PowerUpType, Long> =
        if (type.durationMs > 0L) effects + (type to type.durationMs) else effects

    companion object {
        const val DEFAULT_DROP_CHANCE = 0.15f
    }
}
