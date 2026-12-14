package com.example.game3231102.Game

import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.controller.ScoreController
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.model.Score
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la HU-05: puntuación y récords.
 */
class HU05PuntuacionTest {

    private val scores = ScoreController(rankingSize = 5)
    private val frame = GameConstants.FRAME_DELAY_MS

    @Test
    fun cadaEnemigoDestruidoSumaSusPuntos() {
        val score = scores.addPointsFor(
            Score(current = 0),
            listOf(Enemy(points = 10), Enemy(points = 25))
        )
        assertEquals(35, score.current)
    }

    @Test
    fun sinEnemigosDestruidosNoCambiaLaPuntuacion() {
        val score = Score(current = 40)
        assertEquals(score, scores.addPointsFor(score, emptyList()))
    }

    @Test
    fun alTerminarSeRegistraElResultadoYElRecord() {
        val final = scores.registerFinalScore(Score(current = 120, best = 100))
        assertEquals(120, final.best)
        assertEquals(120, final.lastFinal)
        assertTrue(final.isNewRecord)
        assertEquals(listOf(120), final.ranking)
    }

    @Test
    fun unaPuntuacionMenorNoCambiaElRecord() {
        val final = scores.registerFinalScore(Score(current = 50, best = 100, ranking = listOf(100)))
        assertEquals(100, final.best)
        assertFalse(final.isNewRecord)
        assertEquals(listOf(100, 50), final.ranking)
    }

    @Test
    fun laClasificacionGuardaSoloLasMejoresOrdenadas() {
        var score = Score()
        for (points in listOf(30, 90, 10, 70, 50, 80, 20)) {
            score = scores.registerFinalScore(scores.resetForNewGame(score).copy(current = points))
        }
        assertEquals(listOf(90, 80, 70, 50, 30), score.ranking)
        assertEquals(90, score.best)
    }

    @Test
    fun elMarcadorSeReiniciaPeroElRecordSeConserva() {
        val reset = scores.resetForNewGame(
            Score(current = 70, best = 200, ranking = listOf(200, 70), lastFinal = 70, isNewRecord = true)
        )
        assertEquals(0, reset.current)
        assertEquals(200, reset.best)
        assertEquals(listOf(200, 70), reset.ranking)
        assertNull(reset.lastFinal)
        assertFalse(reset.isNewRecord)
    }

    @Test
    fun losPuntosSeVenEnTiempoRealYSeGuardanAlGanar() {
        // Desde la HU-06 hay varios tipos; aquí se usan solo básicos para que sea predecible.
        val manager = GameManager(
            enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
            bossController = null // desde la HU-09: sin jefe, se gana al superar el último nivel
        )
        manager.onCanvasSizeChanged(1080f, 1920f)
        manager.startGame()
        manager.toggleAutoFire()
        var maxScoreSeen = 0
        var guard = 0
        while (manager.state.status == GameStatus.PLAYING && guard++ < 40_000) {
            val player = manager.state.player!!
            manager.state.enemies.maxByOrNull { it.y }?.let { target ->
                val targetX = target.x + target.width / 2f - player.width / 2f
                manager.onPlayerDrag((targetX - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            manager.update(frame)
            // La puntuación siempre coincide con los enemigos destruidos × 10 (solo básicos)
            if (manager.state.status == GameStatus.PLAYING) {
                assertEquals(
                    manager.state.enemiesDestroyed * EnemyType.BASIC.points,
                    manager.state.score.current
                )
            }
            maxScoreSeen = maxOf(maxScoreSeen, manager.state.score.current)
        }
        val s = manager.state.score
        assertTrue(maxScoreSeen > 0)
        assertEquals(s.current, s.lastFinal)
        assertEquals(s.current, s.best)
        assertEquals(listOf(s.current), s.ranking)

        // Nueva partida: el marcador vuelve a 0 y el récord se mantiene
        manager.restart()
        assertEquals(0, manager.state.score.current)
        assertEquals(s.best, manager.state.score.best)
    }
}
