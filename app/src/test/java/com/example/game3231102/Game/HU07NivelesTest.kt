package com.example.game3231102.Game

import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.manager.LevelManager
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Pruebas de la HU-07: niveles y dificultad progresiva.
 */
class HU07NivelesTest {

    private val levels = LevelManager()
    private val frame = GameConstants.FRAME_DELAY_MS

    @Test
    fun existenAlMenosTresNiveles() {
        assertTrue(levels.levels.size >= 3)
        assertEquals((1..levels.levels.size).toList(), levels.levels.map { it.number })
    }

    @Test
    fun cadaNivelEsMasDificilQueElAnterior() {
        levels.levels.zipWithNext().forEach { (a, b) ->
            assertTrue("Nivel ${b.number} más rápido", b.enemySpeedMultiplier > a.enemySpeedMultiplier)
            assertTrue("Nivel ${b.number} más frecuente", b.spawnIntervalMs < a.spawnIntervalMs)
            assertTrue("Nivel ${b.number} pide más puntos", b.scoreToComplete > a.scoreToComplete)
            assertTrue("Nivel ${b.number} igual o más variado", b.spawnTable.size >= a.spawnTable.size)
        }
    }

    @Test
    fun seSuperaElNivelAlAlcanzarLaPuntuacion() {
        val meta = levels.levelConfig(1).scoreToComplete
        assertFalse(levels.isLevelCompleted(1, meta - 1))
        assertTrue(levels.isLevelCompleted(1, meta))
    }

    @Test
    fun losEnemigosDeNivelesAltosSonMasRapidos() {
        val factory = EnemyFactory(Random(3), spawnTable = mapOf(EnemyType.BASIC to 1))
        val controller = EnemyController(factory)
        val enNivel1 = controller.createEnemy(1080f, levels.levelConfig(1))
        val enNivel3 = controller.createEnemy(1080f, levels.levelConfig(3))
        assertEquals(EnemyType.BASIC.speed * 1.0f, enNivel1.speed)
        assertEquals(EnemyType.BASIC.speed * 1.5f, enNivel3.speed)
    }

    @Test
    fun elNivel1NoTieneResistentesNiPerseguidores() {
        val tabla = levels.levelConfig(1).spawnTable
        assertFalse(tabla.containsKey(EnemyType.TANK))
        assertFalse(tabla.containsKey(EnemyType.CHASER))
        assertTrue(levels.levelConfig(3).spawnTable.containsKey(EnemyType.TANK))
    }

    @Test
    fun laPartidaAvanzaDeNivelYGanaAlFinal() {
        val manager = GameManager(
            enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
            bossController = null // el jefe se prueba en la HU-09
        )
        manager.onCanvasSizeChanged(1080f, 1920f)
        manager.startGame()
        assertEquals(1, manager.state.level)
        assertTrue(manager.state.levelBannerMs > 0L) // aviso "NIVEL 1"
        manager.toggleAutoFire()

        val nivelesVistos = mutableListOf(1)
        var guard = 0
        while (manager.state.status == GameStatus.PLAYING && guard++ < 40_000) {
            val player = manager.state.player!!
            manager.state.enemies.maxByOrNull { it.y }?.let { target ->
                val targetX = target.x + target.width / 2f - player.width / 2f
                manager.onPlayerDrag((targetX - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            val antes = manager.state.level
            manager.update(frame)
            if (manager.state.level != antes) {
                nivelesVistos += manager.state.level
                // Al subir de nivel aparece el aviso
                assertEquals(GameConstants.LEVEL_BANNER_MS, manager.state.levelBannerMs)
            }
        }
        assertEquals(listOf(1, 2, 3), nivelesVistos)
        assertEquals(GameStatus.VICTORY, manager.state.status)
    }

    @Test
    fun elIntervaloDeAparicionDependeDelNivel() {
        val manager = GameManager(
            levelManager = LevelManager(
                listOf(levels.levelConfig(1).copy(spawnIntervalMs = 300L))
            )
        )
        manager.onCanvasSizeChanged(1080f, 1920f)
        manager.startGame()
        manager.update(299L)
        assertEquals(0, manager.state.enemies.size)
        manager.update(1L)
        assertEquals(1, manager.state.enemies.size)
    }
}
