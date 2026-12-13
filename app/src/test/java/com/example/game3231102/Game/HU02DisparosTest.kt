package com.example.game3231102.Game

import com.example.game3231102.Game.controller.BulletController
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la HU-02: sistema de disparos.
 */
class HU02DisparosTest {

    private fun managerListo(width: Float = 1080f, height: Float = 1920f): GameManager {
        val manager = GameManager()
        manager.onCanvasSizeChanged(width, height)
        manager.startGame() // desde la HU-04 la partida empieza en el menú
        return manager
    }

    @Test
    fun laNavePuedeDisparar() {
        val manager = managerListo()
        assertTrue(manager.shoot())
        assertEquals(1, manager.state.bullets.size)
    }

    @Test
    fun elProyectilSaleDeLaPuntaDeLaNave() {
        val player = Player(x = 100f, y = 500f)
        val bullet = BulletController().createBullet(player, speed = 15f)
        assertEquals(player.x + player.width / 2f, bullet.x + bullet.width / 2f)
        assertEquals(player.y - bullet.height, bullet.y)
    }

    @Test
    fun losProyectilesSubenCadaFrame() {
        val manager = managerListo()
        manager.shoot()
        val yInicial = manager.state.bullets.first().y
        manager.update(GameConstants.FRAME_DELAY_MS)
        assertEquals(yInicial - GameConstants.BULLET_SPEED, manager.state.bullets.first().y)
    }

    @Test
    fun losProyectilesDesaparecenAlSalir() {
        val controller = BulletController()
        assertTrue(controller.isOutOfScreen(Bullet(x = 0f, y = -21f)))
        assertFalse(controller.isOutOfScreen(Bullet(x = 0f, y = 0f)))

        val manager = managerListo(height = 400f)
        manager.shoot()
        repeat(100) { manager.update(GameConstants.FRAME_DELAY_MS) }
        assertEquals(0, manager.state.bullets.size)
    }

    @Test
    fun laFrecuenciaDeDisparoEstaControlada() {
        val manager = managerListo()
        assertTrue(manager.shoot())
        // Disparos inmediatos se rechazan.
        repeat(10) { assertFalse(manager.shoot()) }
        assertEquals(1, manager.state.bullets.size)

        // Al pasar el tiempo de espera se puede volver a disparar.
        manager.update(GameConstants.FIRE_COOLDOWN_MS)
        assertTrue(manager.shoot())
    }

    @Test
    fun elDisparoAutomaticoGeneraProyectiles() {
        val manager = managerListo()
        manager.toggleAutoFire()
        assertTrue(manager.state.autoFire)
        repeat((GameConstants.AUTO_FIRE_INTERVAL_MS / GameConstants.FRAME_DELAY_MS + 1).toInt()) {
            manager.update(GameConstants.FRAME_DELAY_MS)
        }
        assertTrue(manager.state.bullets.isNotEmpty())
    }

    @Test
    fun laVelocidadSePuedeCambiarDentroDelRango() {
        val manager = managerListo()
        manager.setBulletSpeed(30f)
        assertEquals(30f, manager.state.bulletSpeed)
        manager.setBulletSpeed(1000f)
        assertEquals(GameConstants.BULLET_MAX_SPEED, manager.state.bulletSpeed)
        manager.setBulletSpeed(0f)
        assertEquals(GameConstants.BULLET_MIN_SPEED, manager.state.bulletSpeed)
    }

    @Test
    fun elDisparoFuncionaEnPantallasDistintas() {
        val tamanos = listOf(480f to 800f, 720f to 1280f, 1080f to 1920f, 1600f to 2560f)
        for ((ancho, alto) in tamanos) {
            val manager = managerListo(ancho, alto)
            assertTrue(manager.shoot())
            val bullet = manager.state.bullets.first()
            assertTrue(bullet.x >= 0f && bullet.x + bullet.width <= ancho)
            assertTrue(bullet.y in 0f..alto)
        }
    }
}
