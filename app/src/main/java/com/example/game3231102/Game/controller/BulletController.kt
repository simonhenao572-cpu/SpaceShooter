package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.Player

/**
 * Reglas de creación y movimiento de los proyectiles.
 */
class BulletController {

    /** Crea un proyectil centrado en la punta de la nave. */
    fun createBullet(player: Player, speed: Float): Bullet {
        val probe = Bullet(x = 0f, y = 0f, speed = speed)
        return probe.copy(
            x = player.x + player.width / 2f - probe.width / 2f,
            y = player.y - probe.height
        )
    }

    /**
     * Crea los proyectiles de un disparo. Con disparo doble (HU-08) salen dos,
     * uno a cada lado de la punta de la nave.
     */
    fun createShot(player: Player, speed: Float, doubleShot: Boolean): List<Bullet> {
        val center = createBullet(player, speed)
        if (!doubleShot) return listOf(center)
        val offset = player.width / 3f
        return listOf(center.copy(x = center.x - offset), center.copy(x = center.x + offset))
    }

    /** Mueve el proyectil hacia arriba según su velocidad. */
    fun moveBullet(bullet: Bullet): Bullet {
        return bullet.copy(y = bullet.y - bullet.speed)
    }

    /** El proyectil salió por la parte superior de la pantalla. */
    fun isOutOfScreen(bullet: Bullet): Boolean {
        return bullet.y + bullet.height < 0f
    }
}
