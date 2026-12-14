package com.example.game3231102.Game

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.game3231102.Game.data.RecordRepository
import com.example.game3231102.Game.model.GameRecord
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de la HU-12 en el emulador: guardan y leen de verdad con DataStore.
 */
@RunWith(AndroidJUnit4::class)
class HU12PersistenciaTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun record(score: Int, date: Long) =
        GameRecord(dateMillis = date, score = score, level = 2, enemiesDestroyed = 7, durationMs = 61_000, victory = false)

    @Before
    fun limpiar() = runBlocking { RecordRepository(context).clearRecords() }

    @Test
    fun seGuardaYSeRecuperaUnaPartida() = runBlocking {
        val repo = RecordRepository(context)
        repo.saveRecord(record(350, 1_000L))
        assertEquals(listOf(record(350, 1_000L)), repo.loadRecords())
    }

    @Test
    fun losDatosSeConservanConOtraInstancia() = runBlocking {
        RecordRepository(context).saveRecord(record(500, 2_000L))
        // Una instancia nueva (como al volver a abrir la app) lee lo mismo
        val leidos = RecordRepository(context).loadRecords()
        assertEquals(1, leidos.size)
        assertEquals(500, leidos.first().score)
    }

    @Test
    fun seGuardanVariasPartidasYSoloLasUltimas50() = runBlocking {
        val repo = RecordRepository(context)
        repeat(55) { repo.saveRecord(record(it * 10, it.toLong())) }
        val leidos = repo.loadRecords()
        assertEquals(RecordRepository.MAX_RECORDS, leidos.size)
        assertTrue(leidos.none { it.dateMillis < 5 }) // las 5 más antiguas se descartaron
    }

    @Test
    fun laConfiguracionDeAudioSeGuarda() = runBlocking {
        val repo = RecordRepository(context)
        repo.saveAudioSettings(music = false, effects = true)
        assertEquals(false to true, RecordRepository(context).loadAudioSettings())
        repo.saveAudioSettings(music = true, effects = true)
    }
}
