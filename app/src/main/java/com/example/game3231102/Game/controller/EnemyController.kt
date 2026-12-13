package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.utils.GameConstants
import kotlin.random.Random

/**
 * Reglas de creación y movimiento de los enemigos.
 */
class EnemyController(
    private val random: Random = Random.Default
) {

    /** Crea un enemigo arriba de la pantalla en una X aleatoria. */
    fun createEnemy(canvasWidth: Float): Enemy {
        val maxX = (canvasWidth - GameConstants.ENEMY_WIDTH).coerceAtLeast(0f)
        return Enemy(x = random.nextFloat() * maxX, y = 0f)
    }

    /** Mueve un enemigo hacia abajo. */
    fun moveEnemy(enemy: Enemy, speed: Float): Enemy {
        return enemy.copy(y = enemy.y + speed)
    }

    /** Indica si el enemigo ya salió por la parte de abajo. */
    fun isOutOfScreen(enemy: Enemy, canvasHeight: Float): Boolean {
        return enemy.y >= canvasHeight
    }
}
