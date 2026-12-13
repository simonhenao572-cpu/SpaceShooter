package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.Collidable
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Player

/**
 * Detección de colisiones con rectángulos (AABB: Axis-Aligned Bounding Box).
 * Es una clase independiente: no sabe nada de Compose ni de la pantalla.
 */
class CollisionController {

    /** Resultado de revisar todos los proyectiles contra todos los enemigos. */
    data class BulletHitResult(
        val remainingBullets: List<Bullet>,
        val remainingEnemies: List<Enemy>,
        val destroyedEnemies: List<Enemy>
    )

    /**
     * Dos rectángulos se tocan si se cruzan en el eje X Y en el eje Y.
     * Si solo se tocan el borde (sin superponerse) no cuenta.
     */
    fun intersects(a: Collidable, b: Collidable): Boolean {
        return a.x < b.x + b.width &&
            a.x + a.width > b.x &&
            a.y < b.y + b.height &&
            a.y + a.height > b.y
    }

    /**
     * Revisa los impactos proyectil-enemigo.
     * - Cada proyectil puede golpear a UN solo enemigo y luego desaparece.
     * - Cada enemigo golpeado se destruye una sola vez aunque lo toquen 2 proyectiles.
     */
    fun checkBulletEnemyCollisions(
        bullets: List<Bullet>,
        enemies: List<Enemy>
    ): BulletHitResult {
        val remainingBullets = mutableListOf<Bullet>()
        val aliveEnemies = enemies.toMutableList()
        val destroyed = mutableListOf<Enemy>()

        for (bullet in bullets) {
            val target = aliveEnemies.firstOrNull { intersects(bullet, it) }
            if (target == null) {
                remainingBullets += bullet
            } else {
                aliveEnemies.remove(target)
                destroyed += target
                // El proyectil impactado no se agrega: desaparece.
            }
        }
        return BulletHitResult(remainingBullets, aliveEnemies, destroyed)
    }

    /** Enemigos que están tocando la nave del jugador. */
    fun enemiesHittingPlayer(enemies: List<Enemy>, player: Player): List<Enemy> {
        return enemies.filter { intersects(it, player) }
    }
}
