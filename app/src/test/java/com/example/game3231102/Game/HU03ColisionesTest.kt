package com.example.game3231102.Game

import com.example.game3231102.Game.controller.CollisionController
import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Explosion
import com.example.game3231102.Game.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la HU-03: sistema de colisiones.
 */
class HU03ColisionesTest {

    private val collisions = CollisionController()

    @Test
    fun rectangulosSuperpuestosChocan() {
        val enemy = Enemy(x = 100f, y = 100f) // 50 x 40
        assertTrue(collisions.intersects(Bullet(x = 120f, y = 120f), enemy))
    }

    @Test
    fun rectangulosSeparadosNoChocan() {
        val enemy = Enemy(x = 100f, y = 100f)
        assertFalse(collisions.intersects(Bullet(x = 300f, y = 120f), enemy))
        assertFalse(collisions.intersects(Bullet(x = 120f, y = 300f), enemy))
        // Solo tocando el borde no cuenta
        assertFalse(collisions.intersects(Bullet(x = 150f, y = 120f), enemy))
    }

    @Test
    fun elProyectilDestruyeAlEnemigoYDesaparece() {
        val result = collisions.checkBulletEnemyCollisions(
            bullets = listOf(Bullet(x = 120f, y = 120f)),
            enemies = listOf(Enemy(x = 100f, y = 100f))
        )
        assertEquals(1, result.destroyedEnemies.size)
        assertEquals(0, result.remainingEnemies.size)
        assertEquals(0, result.remainingBullets.size)
    }

    @Test
    fun losEnemigosNoDesaparecenSinCausa() {
        val enemies = listOf(Enemy(x = 0f, y = 0f), Enemy(x = 500f, y = 500f))
        val result = collisions.checkBulletEnemyCollisions(
            bullets = listOf(Bullet(x = 900f, y = 900f)),
            enemies = enemies
        )
        assertEquals(enemies, result.remainingEnemies)
        assertEquals(0, result.destroyedEnemies.size)
        assertEquals(1, result.remainingBullets.size)
    }

    @Test
    fun unProyectilNoDestruyeVariosEnemigos() {
        // Dos enemigos superpuestos y un solo proyectil
        val result = collisions.checkBulletEnemyCollisions(
            bullets = listOf(Bullet(x = 120f, y = 120f)),
            enemies = listOf(Enemy(x = 100f, y = 100f), Enemy(x = 110f, y = 110f))
        )
        assertEquals(1, result.destroyedEnemies.size)
        assertEquals(1, result.remainingEnemies.size)
    }

    @Test
    fun dosProyectilesEnElMismoEnemigoSoloLoDestruyenUnaVez() {
        val result = collisions.checkBulletEnemyCollisions(
            bullets = listOf(Bullet(x = 110f, y = 110f), Bullet(x = 130f, y = 110f)),
            enemies = listOf(Enemy(x = 100f, y = 100f))
        )
        assertEquals(1, result.destroyedEnemies.size)
        // El segundo proyectil sigue su camino
        assertEquals(1, result.remainingBullets.size)
    }

    @Test
    fun seDetectaElChoqueEnemigoJugador() {
        val player = Player(x = 200f, y = 800f)
        val enemies = listOf(Enemy(x = 210f, y = 790f), Enemy(x = 0f, y = 0f))
        assertEquals(1, collisions.enemiesHittingPlayer(enemies, player).size)
    }

    @Test
    fun variosProyectilesYEnemigosAlMismoTiempo() {
        val enemies = (0 until 10).map { Enemy(x = it * 100f, y = 100f) }
        val bullets = (0 until 10).map { Bullet(x = it * 100f + 20f, y = 110f) } +
            listOf(Bullet(x = 2000f, y = 2000f))
        val result = collisions.checkBulletEnemyCollisions(bullets, enemies)
        assertEquals(10, result.destroyedEnemies.size)
        assertEquals(0, result.remainingEnemies.size)
        assertEquals(1, result.remainingBullets.size)
    }

    @Test
    fun laExplosionTerminaDespuesDeSuDuracion() {
        val explosion = Explosion(centerX = 0f, centerY = 0f, durationMs = 400L)
        assertFalse(explosion.isFinished)
        assertEquals(0.5f, explosion.copy(ageMs = 200L).progress)
        assertTrue(explosion.copy(ageMs = 400L).isFinished)
    }
}
