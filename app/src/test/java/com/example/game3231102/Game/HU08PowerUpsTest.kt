package com.example.game3231102.Game

import com.example.game3231102.Game.controller.BulletController
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.controller.PowerUpController
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.model.PowerUpType
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Pruebas de la HU-08: Power-Ups y mejoras de la nave.
 */
class HU08PowerUpsTest {

    private val width = 1080f
    private val height = 1920f
    private val frame = GameConstants.FRAME_DELAY_MS

    @Test
    fun existenAlMenosTresTiposDeMejora() {
        assertTrue(PowerUpType.values().size >= 3)
    }

    @Test
    fun unEnemigoDestruidoPuedeSoltarUnaMejoraDentroDeLaPantalla() {
        val siempre = PowerUpController(Random(1), dropChance = 1f)
        val nunca = PowerUpController(Random(1), dropChance = 0f)
        val enemy = Enemy(x = width - 10f, y = 300f)
        val drop = siempre.maybeDrop(enemy, width)
        assertNotNull(drop)
        assertTrue(drop!!.x + drop.width <= width)
        assertNull(nunca.maybeDrop(enemy, width))
    }

    @Test
    fun losEfectosDuranYTerminan() {
        val controller = PowerUpController()
        var effects = controller.activate(emptyMap(), PowerUpType.DOUBLE_SHOT)
        assertEquals(PowerUpType.DOUBLE_SHOT.durationMs, effects[PowerUpType.DOUBLE_SHOT])
        effects = controller.tick(effects, PowerUpType.DOUBLE_SHOT.durationMs - 1)
        assertTrue(effects.containsKey(PowerUpType.DOUBLE_SHOT))
        effects = controller.tick(effects, 1)
        assertFalse(effects.containsKey(PowerUpType.DOUBLE_SHOT))
    }

    @Test
    fun recogerOtraVezRenuevaLaDuracion() {
        val controller = PowerUpController()
        var effects = controller.activate(emptyMap(), PowerUpType.SHIELD)
        effects = controller.tick(effects, 5_000L)
        effects = controller.activate(effects, PowerUpType.SHIELD)
        assertEquals(PowerUpType.SHIELD.durationMs, effects[PowerUpType.SHIELD])
    }

    @Test
    fun elDisparoDobleCreaDosProyectiles() {
        val player = Player(x = 500f, y = 1500f)
        val bullets = BulletController()
        assertEquals(1, bullets.createShot(player, 15f, doubleShot = false).size)
        val doble = bullets.createShot(player, 15f, doubleShot = true)
        assertEquals(2, doble.size)
        // simétricos respecto al centro de la nave
        val centro = player.x + player.width / 2f
        val izq = doble[0].x + doble[0].width / 2f
        val der = doble[1].x + doble[1].width / 2f
        assertEquals(centro - izq, der - centro, 0.001f)
    }

    /** Partida con enemigos básicos que siempre sueltan la mejora indicada. */
    private fun partidaCon(type: PowerUpType): GameManager = GameManager(
        enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
        powerUpController = PowerUpController(Random(5), dropChance = 1f, allowedTypes = listOf(type))
    ).apply {
        onCanvasSizeChanged(width, height)
        startGame()
    }

    /** Apunta al enemigo más bajo y dispara hasta destruir uno (que suelta una mejora). */
    private fun GameManager.destruirUnEnemigo() {
        if (!state.autoFire) toggleAutoFire()
        var guard = 0
        while (state.enemiesDestroyed == 0 && guard++ < 5_000) {
            val player = state.player!!
            state.enemies.maxByOrNull { it.y }?.let { target ->
                val targetX = target.x + target.width / 2f - player.width / 2f
                onPlayerDrag((targetX - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            update(frame)
        }
        toggleAutoFire()
    }

    /** Lleva la nave hasta la mejora que está cayendo para recogerla. */
    private fun GameManager.recogerMejora(): Boolean {
        val p = state.powerUps.firstOrNull() ?: return false
        val player = state.player!!
        onPlayerDrag(
            (p.x - player.x) / GameConstants.DRAG_SENSITIVITY,
            (p.y + p.speed - player.y) / GameConstants.DRAG_SENSITIVITY
        )
        update(frame)
        return state.powerUps.isEmpty()
    }

    private fun GameManager.destruirYRecoger(): Boolean {
        destruirUnEnemigo()
        return recogerMejora()
    }

    @Test
    fun laNaveRecogeLaMejoraYSeActivaElEfecto() {
        val manager = partidaCon(PowerUpType.DOUBLE_SHOT)
        assertTrue(manager.destruirYRecoger())
        assertTrue(manager.state.hasEffect(PowerUpType.DOUBLE_SHOT))

        // Con el efecto activo cada disparo saca 2 proyectiles
        repeat(20) { manager.update(frame) }
        val antes = manager.state.bullets.size
        assertTrue(manager.shoot())
        assertEquals(antes + 2, manager.state.bullets.size)
    }

    @Test
    fun laVidaExtraSumaUnaVida() {
        val manager = partidaCon(PowerUpType.EXTRA_LIFE)
        manager.destruirUnEnemigo()
        val vidas = manager.state.lives
        assertTrue(manager.recogerMejora())
        assertEquals(vidas + 1, manager.state.lives)
    }

    @Test
    fun conEscudoNoSePierdenVidas() {
        val manager = partidaCon(PowerUpType.SHIELD)
        assertTrue(manager.destruirYRecoger())
        assertTrue(manager.state.hasEffect(PowerUpType.SHIELD))
        val vidas = manager.state.lives
        // Llevar la nave hasta un enemigo
        var guard = 0
        while (manager.state.enemies.isEmpty() && guard++ < 200) manager.update(frame)
        val enemy = manager.state.enemies.first()
        val player = manager.state.player!!
        manager.onPlayerDrag(
            (enemy.x - player.x) / GameConstants.DRAG_SENSITIVITY,
            (enemy.y + enemy.speed - player.y) / GameConstants.DRAG_SENSITIVITY
        )
        manager.update(frame)
        assertEquals(vidas, manager.state.lives)
    }

    @Test
    fun elDisparoRapidoReduceElTiempoEntreDisparos() {
        val manager = partidaCon(PowerUpType.RAPID_FIRE)
        assertTrue(manager.destruirYRecoger())
        assertTrue(manager.state.hasEffect(PowerUpType.RAPID_FIRE))
        repeat(20) { manager.update(frame) }
        assertTrue(manager.shoot())
        // Medio tiempo de espera ya basta para volver a disparar
        manager.update(GameConstants.FIRE_COOLDOWN_MS / 2)
        assertTrue(manager.shoot())
    }
}
