package com.example.game3231102.Game

import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la HU-04: vidas y estados del juego.
 *
 * Para provocar choques se mueve la nave (con la misma API que usa el arrastre)
 * hasta un enemigo que ya está en pantalla.
 */
class HU04VidasEstadosTest {

    private val width = 1080f
    private val height = 1920f
    private val frame = GameConstants.FRAME_DELAY_MS

    /** Avanza la partida hasta que aparezca un enemigo y lo coloca sobre la nave. */
    private fun GameManager.forceEnemyOnPlayer() {
        val player = state.player!!
        // Si no hay enemigos, se avanza hasta que aparezca uno.
        while (state.enemies.isEmpty() && state.status == GameStatus.PLAYING) update(frame)
        val enemy: Enemy = state.enemies.first()
        // Mover la nave hasta el enemigo (arrastre de 1:1 dividiendo por la sensibilidad)
        onPlayerDrag(
            (enemy.x - player.x) / GameConstants.DRAG_SENSITIVITY,
            (enemy.y + GameConstants.ENEMY_SPEED - player.y) / GameConstants.DRAG_SENSITIVITY
        )
    }

    /**
     * Partida con solo enemigos básicos (verticales). Desde la HU-06 existen
     * perseguidores que buscan la nave y harían las pruebas de vidas impredecibles.
     */
    private fun nuevaPartida(): GameManager = GameManager(
        enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
        bossController = null // desde la HU-09: sin jefe, se gana al superar el último nivel
    ).apply {
        onCanvasSizeChanged(width, height)
        startGame()
    }

    /** Devuelve la nave a la parte de abajo, lejos de los enemigos que aparecen arriba. */
    private fun GameManager.moverNaveAbajo() {
        onPlayerDrag(0f, height)
    }

    @Test
    fun laPartidaEmpiezaEnElMenuConVidasDefinidas() {
        val manager = GameManager()
        manager.onCanvasSizeChanged(width, height)
        assertEquals(GameStatus.MENU, manager.state.status)
        assertEquals(GameConstants.INITIAL_LIVES, manager.state.lives)

        manager.startGame()
        assertEquals(GameStatus.PLAYING, manager.state.status)
    }

    @Test
    fun unImpactoValidoDescuentaUnaVida() {
        val manager = nuevaPartida()
        manager.forceEnemyOnPlayer()
        manager.update(frame)
        assertEquals(GameConstants.INITIAL_LIVES - 1, manager.state.lives)
        assertTrue(manager.state.isInvulnerable)
    }

    @Test
    fun noSePierdenVariasVidasDuranteLaInvulnerabilidad() {
        val manager = nuevaPartida()
        // Esperar a que haya al menos 2 enemigos en pantalla
        while (manager.state.enemies.size < 2) manager.update(frame)
        manager.forceEnemyOnPlayer()
        manager.update(frame)
        val vidasDespuesDelGolpe = manager.state.lives

        // Otro choque inmediato no cuenta porque la nave es invulnerable
        manager.forceEnemyOnPlayer()
        manager.update(frame)
        assertEquals(vidasDespuesDelGolpe, manager.state.lives)
    }

    @Test
    fun laInvulnerabilidadTerminaConElTiempo() {
        val manager = nuevaPartida()
        manager.forceEnemyOnPlayer()
        manager.update(frame)
        manager.moverNaveAbajo()
        repeat((GameConstants.INVULNERABILITY_MS / frame + 1).toInt()) { manager.update(frame) }
        assertFalse(manager.state.isInvulnerable)
    }

    @Test
    fun alLlegarACeroVidasTerminaLaPartida() {
        val manager = nuevaPartida()
        var guard = 0
        while (manager.state.status == GameStatus.PLAYING && guard < 50) {
            manager.forceEnemyOnPlayer()
            manager.update(frame)
            // esperar a que pase la invulnerabilidad
            repeat((GameConstants.INVULNERABILITY_MS / frame + 1).toInt()) { manager.update(frame) }
            guard++
        }
        assertEquals(0, manager.state.lives)
        assertEquals(GameStatus.GAME_OVER, manager.state.status)
    }

    @Test
    fun laPausaDetieneLaPartidaYSePuedeReanudar() {
        val manager = nuevaPartida()
        repeat(60) { manager.update(frame) } // aparecen enemigos
        manager.pause()
        assertEquals(GameStatus.PAUSED, manager.state.status)

        val congelado = manager.state
        repeat(30) { manager.update(frame) }
        assertEquals(congelado, manager.state) // nada se movió
        assertFalse(manager.shoot())          // no se puede disparar en pausa

        manager.resume()
        assertEquals(GameStatus.PLAYING, manager.state.status)
    }

    @Test
    fun elReinicioRestableceTodo() {
        val manager = nuevaPartida()
        manager.forceEnemyOnPlayer()
        manager.update(frame)
        manager.shoot()
        repeat(60) { manager.update(frame) }

        manager.restart()
        val s = manager.state
        assertEquals(GameStatus.PLAYING, s.status)
        assertEquals(GameConstants.INITIAL_LIVES, s.lives)
        assertEquals(0, s.enemies.size)
        assertEquals(0, s.bullets.size)
        assertEquals(0, s.enemiesDestroyed)
        assertEquals(0, s.score.current)
        assertEquals((width - s.player!!.width) / 2f, s.player!!.x)
    }

    @Test
    fun enGameOverNoSeMueveNada() {
        val manager = nuevaPartida()
        var guard = 0
        while (manager.state.status == GameStatus.PLAYING && guard++ < 50) {
            manager.forceEnemyOnPlayer()
            manager.update(frame)
            repeat((GameConstants.INVULNERABILITY_MS / frame + 1).toInt()) { manager.update(frame) }
        }
        assertEquals(GameStatus.GAME_OVER, manager.state.status)
        val fin = manager.state
        repeat(30) { manager.update(frame) }
        assertEquals(fin, manager.state)
    }

    @Test
    fun alDestruirSuficientesEnemigosSeGana() {
        val manager = nuevaPartida()
        manager.toggleAutoFire()
        var frames = 0
        // "Piloto automático": la nave se coloca debajo del enemigo más bajo y dispara sola.
        while (manager.state.status == GameStatus.PLAYING && frames < 40_000) {
            val player = manager.state.player!!
            val target = manager.state.enemies.maxByOrNull { it.y }
            if (target != null) {
                val targetX = target.x + target.width / 2f - player.width / 2f
                manager.onPlayerDrag((targetX - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            manager.update(frame)
            frames++
        }
        assertEquals(GameStatus.VICTORY, manager.state.status)
        // Desde la HU-07 se gana al superar el último nivel
        val ultimo = manager.levelManager.levels.last()
        assertTrue(manager.state.score.current >= ultimo.scoreToComplete)
    }
}
