package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Level
import com.example.game3231102.Game.model.MovementPattern
import com.example.game3231102.Game.model.Player

/**
 * Reglas de creación y movimiento de los enemigos.
 * Cada patrón de movimiento (HU-06) se resuelve aquí.
 */
class EnemyController(
    val factory: EnemyFactory = EnemyFactory()
) {

    /** Crea un enemigo aleatorio arriba de la pantalla (usa EnemyFactory). */
    fun createEnemy(canvasWidth: Float): Enemy = factory.createRandom(canvasWidth)

    /** Crea un enemigo con las reglas del nivel actual (HU-07). */
    fun createEnemy(canvasWidth: Float, level: Level): Enemy =
        factory.createRandom(canvasWidth, level.spawnTable, level.enemySpeedMultiplier)

    /** Mueve un enemigo hacia abajo (movimiento vertical simple). */
    fun moveEnemy(enemy: Enemy, speed: Float): Enemy {
        return enemy.copy(y = enemy.y + speed)
    }

    /**
     * Mueve el enemigo según su patrón. Nunca lo deja salir por los lados.
     * @param player la nave, para los enemigos perseguidores (puede ser null).
     */
    fun move(enemy: Enemy, canvasWidth: Float, player: Player?): Enemy {
        val maxX = (canvasWidth - enemy.width).coerceAtLeast(0f)
        val moved = when (enemy.type.movement) {
            MovementPattern.VERTICAL -> moveEnemy(enemy, enemy.speed)

            MovementPattern.HORIZONTAL, MovementPattern.DIAGONAL -> {
                var vx = enemy.vx
                var x = enemy.x + vx
                // Rebote en los bordes
                if (x <= 0f || x >= maxX) vx = -vx
                x = x.coerceIn(0f, maxX)
                enemy.copy(x = x, y = enemy.y + enemy.speed, vx = vx)
            }

            MovementPattern.CHASER -> {
                val targetX = if (player != null) {
                    player.x + player.width / 2f - enemy.width / 2f
                } else {
                    enemy.x
                }
                val step = enemy.type.horizontalSpeed
                val dx = (targetX - enemy.x).coerceIn(-step, step)
                enemy.copy(x = enemy.x + dx, y = enemy.y + enemy.speed)
            }
        }
        return moved.copy(x = moved.x.coerceIn(0f, maxX))
    }

    /** Indica si el enemigo ya salió por la parte de abajo. */
    fun isOutOfScreen(enemy: Enemy, canvasHeight: Float): Boolean {
        return enemy.y >= canvasHeight
    }
}
