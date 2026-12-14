package com.example.game3231102.Game

import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.data.RecordCodec
import com.example.game3231102.Game.data.StatsCalculator
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameRecord
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.ui.formatDuration
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de la HU-12: formato de guardado, estadísticas y registro de partidas.
 * (La lectura y escritura real con DataStore se prueba en androidTest/HU12PersistenciaTest.)
 */
class HU12EstadisticasTest {

    private val partidas = listOf(
        GameRecord(dateMillis = 100, score = 300, level = 2, enemiesDestroyed = 20, durationMs = 90_000, victory = false),
        GameRecord(dateMillis = 200, score = 1900, level = 3, enemiesDestroyed = 45, durationMs = 300_000, victory = true),
        GameRecord(dateMillis = 300, score = 300, level = 1, enemiesDestroyed = 12, durationMs = 40_000, victory = false)
    )

    @Test
    fun elHistorialSeConvierteATextoYVuelveIgual() {
        val texto = RecordCodec.encode(partidas)
        assertEquals(partidas, RecordCodec.decode(texto))
    }

    @Test
    fun losDatosDaniadosSeIgnoran() {
        assertEquals(emptyList<GameRecord>(), RecordCodec.decode(null))
        assertEquals(emptyList<GameRecord>(), RecordCodec.decode(""))
        val conBasura = RecordCodec.encode(partidas) + "\nesto;no;sirve\n1;2;tres;4;5;0"
        assertEquals(partidas, RecordCodec.decode(conBasura))
    }

    @Test
    fun lasEstadisticasSeCalculanBien() {
        val s = StatsCalculator.stats(partidas)
        assertEquals(3, s.gamesPlayed)
        assertEquals(1900, s.bestScore)
        assertEquals(3, s.maxLevel)
        assertEquals(77, s.totalEnemies)
        assertEquals(1, s.victories)
        assertEquals(430_000L, s.totalPlayTimeMs)
    }

    @Test
    fun laClasificacionVaDeMayorAMenor() {
        val ranking = StatsCalculator.ranking(partidas)
        assertEquals(listOf(1900, 300, 300), ranking.map { it.score })
        // En empate va primero la partida más antigua
        assertEquals(100L, ranking[1].dateMillis)
    }

    @Test
    fun elHistorialMuestraLaMasRecientePrimero() {
        assertEquals(listOf(300L, 200L, 100L), StatsCalculator.history(partidas).map { it.dateMillis })
    }

    @Test
    fun sinPartidasLasEstadisticasEstanEnCero() {
        val s = StatsCalculator.stats(emptyList())
        assertEquals(0, s.gamesPlayed)
        assertEquals(0, s.bestScore)
    }

    @Test
    fun elTiempoSeMuestraEnMinutosYSegundos() {
        assertEquals("1:15", formatDuration(75_000))
        assertEquals("0:05", formatDuration(5_000))
    }

    @Test
    fun alTerminarLaPartidaSeGeneraSuRegistroUnaSolaVez() {
        val manager = GameManager(
            enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
            bossController = null,
            clock = { 123_456L }
        )
        manager.onCanvasSizeChanged(1080f, 1920f)
        manager.startGame()
        assertNull(manager.drainFinishedRecord())

        var guard = 0
        while (manager.state.status == GameStatus.PLAYING && guard++ < 50_000) {
            val player = manager.state.player!!
            manager.state.enemies.maxByOrNull { it.y }?.let { t ->
                manager.onPlayerDrag((t.x - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            manager.update(GameConstants.FRAME_DELAY_MS)
        }
        val record = manager.drainFinishedRecord()
        assertNotNull(record)
        assertEquals(123_456L, record!!.dateMillis)
        assertEquals(manager.state.score.current, record.score)
        assertEquals(manager.state.level, record.level)
        assertTrue(record.durationMs > 0)
        assertNull(manager.drainFinishedRecord()) // no se guarda dos veces
    }

    @Test
    fun alCargarElHistorialSeRecuperanRecordYClasificacion() {
        val manager = GameManager()
        manager.loadHistory(partidas)
        assertEquals(1900, manager.state.score.best)
        assertEquals(listOf(1900, 300, 300), manager.state.score.ranking)
    }
}
