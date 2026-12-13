package com.example.game3231102.Game

import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.PlayerController
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la HU-01: comprueban que, después de reorganizar el código,
 * las funcionalidades que ya existían siguen funcionando igual.
 */
class HU01ArquitecturaTest {

    private val width = 1080f
    private val height = 1920f

    @Test
    fun laNaveNoSaleDelAreaDeJuego() {
        val controller = PlayerController()
        val player = Player()

        val izquierda = controller.moveTo(player, -500f, -500f, width, height)
        assertEquals(0f, izquierda.x)
        assertEquals(0f, izquierda.y)

        val derecha = controller.moveTo(player, 5000f, 5000f, width, height)
        assertEquals(width - player.width, derecha.x)
        assertEquals(height - player.height, derecha.y)
    }

    @Test
    fun laNaveApareceCentradaAbajo() {
        val manager = GameManager()
        manager.onCanvasSizeChanged(width, height)

        val player = manager.state.player
        assertNotNull(player)
        assertEquals((width - player!!.width) / 2f, player.x)
        assertEquals(height - player.height - GameConstants.PLAYER_BOTTOM_MARGIN, player.y)
    }

    @Test
    fun losEnemigosDescienden() {
        val enemy = EnemyController().moveEnemy(Enemy(x = 10f, y = 0f), speed = 5f)
        assertEquals(5f, enemy.y)
        assertEquals(10f, enemy.x)
    }

    @Test
    fun losEnemigosAparecenDentroDelAncho() {
        val controller = EnemyController()
        repeat(200) {
            val enemy = controller.createEnemy(width)
            assertTrue(enemy.x >= 0f)
            assertTrue(enemy.x + enemy.width <= width)
        }
    }

    @Test
    fun seGeneraUnEnemigoCadaIntervalo() {
        val manager = GameManager()
        manager.onCanvasSizeChanged(width, height)
        manager.startGame() // desde la HU-04 la partida empieza en el menú

        manager.update(GameConstants.ENEMY_SPAWN_INTERVAL_MS - 1)
        assertEquals(0, manager.state.enemies.size)

        manager.update(1)
        assertEquals(1, manager.state.enemies.size)
    }

    @Test
    fun losEnemigosQueSalenDesaparecen() {
        val controller = EnemyController()
        assertTrue(controller.isOutOfScreen(Enemy(y = height), height))
        assertFalse(controller.isOutOfScreen(Enemy(y = height - 1f), height))
    }

    @Test
    fun sinTamanoDePantallaNoPasaNada() {
        val manager = GameManager()
        manager.update(GameConstants.ENEMY_SPAWN_INTERVAL_MS * 10)
        assertEquals(0, manager.state.enemies.size)
    }
}
