package com.example.game3231102.Game

import com.example.game3231102.Game.audio.SoundSynth
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.controller.StarfieldController
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.manager.LevelManager
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameEvent
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

/**
 * Pruebas de la HU-11: efectos visuales y sonoros.
 */
class HU11EfectosTest {

    private val width = 1080f
    private val height = 1920f
    private val frame = GameConstants.FRAME_DELAY_MS

    // ---------- Fondo animado (T01) ----------

    @Test
    fun elFondoTieneEstrellasDentroDeLaPantalla() {
        val stars = StarfieldController(Random(1)).create(width, height)
        assertEquals(StarfieldController.DEFAULT_STAR_COUNT, stars.size)
        assertTrue(stars.all { it.x in 0f..width && it.y in 0f..height })
    }

    @Test
    fun lasEstrellasBajanYSeReciclan() {
        val controller = StarfieldController(Random(2))
        var stars = controller.create(width, height)
        val primera = stars.first()
        stars = controller.move(stars, width, height)
        assertEquals(primera.y + primera.speed, stars.first().y)

        // Después de muchos frames sigue habiendo la misma cantidad (no se crean de más: T07)
        repeat(2_000) { stars = controller.move(stars, width, height) }
        assertEquals(StarfieldController.DEFAULT_STAR_COUNT, stars.size)
        assertTrue(stars.all { it.y in 0f..height })
    }

    @Test
    fun elFondoSeMueveEnElMenuPeroNoEnPausa() {
        val manager = GameManager()
        manager.onCanvasSizeChanged(width, height)
        val antes = manager.state.stars
        manager.updateBackground()
        assertTrue(manager.state.stars != antes) // en el menú se mueve

        manager.startGame()
        manager.pause()
        val enPausa = manager.state.stars
        manager.updateBackground()
        assertEquals(enPausa, manager.state.stars)
    }

    // ---------- Disparo y explosiones (T02, T03) ----------

    @Test
    fun alDispararApareceElDestelloYDesaparece() {
        val manager = GameManager().apply { onCanvasSizeChanged(width, height); startGame() }
        manager.shoot()
        assertEquals(GameConstants.MUZZLE_FLASH_MS, manager.state.muzzleFlashMs)
        repeat(5) { manager.update(frame) }
        assertEquals(0L, manager.state.muzzleFlashMs)
    }

    // ---------- Eventos para sonidos (T04) ----------

    @Test
    fun cadaAccionGeneraSuEvento() {
        val manager = GameManager(
            enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
            levelManager = LevelManager(
                LevelManager.DEFAULT_LEVELS.take(2).mapIndexed { i, l -> l.copy(scoreToComplete = 20 + i * 1000) }
            ),
            bossController = null
        ).apply { onCanvasSizeChanged(width, height); startGame() }

        manager.shoot()
        assertEquals(listOf(GameEvent.SHOT), manager.drainEvents())
        assertTrue(manager.drainEvents().isEmpty()) // drain los borra

        // Jugar hasta subir de nivel: aparecen EXPLOSION y LEVEL_UP
        manager.toggleAutoFire()
        val vistos = mutableSetOf<GameEvent>()
        var guard = 0
        while (manager.state.level == 1 && guard++ < 10_000) {
            val player = manager.state.player!!
            manager.state.enemies.maxByOrNull { it.y }?.let { t ->
                manager.onPlayerDrag((t.x + t.width / 2f - player.width / 2f - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            manager.update(frame)
            vistos += manager.drainEvents()
        }
        assertTrue(GameEvent.SHOT in vistos)
        assertTrue(GameEvent.EXPLOSION in vistos)
        assertTrue(GameEvent.LEVEL_UP in vistos)
    }

    @Test
    fun perderGeneraGolpesYGameOver() {
        val manager = GameManager(
            enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
            bossController = null
        ).apply { onCanvasSizeChanged(width, height); startGame() }
        val vistos = mutableSetOf<GameEvent>()
        var guard = 0
        while (manager.state.status == GameStatus.PLAYING && guard++ < 50_000) {
            // La nave se coloca debajo del enemigo más bajo para chocar
            val player = manager.state.player!!
            manager.state.enemies.maxByOrNull { it.y }?.let { t ->
                manager.onPlayerDrag((t.x - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            manager.update(frame)
            vistos += manager.drainEvents()
        }
        assertTrue(GameEvent.PLAYER_HIT in vistos)
        assertTrue(GameEvent.GAME_OVER in vistos)
    }

    // ---------- Sonidos generados (T04, T05, T07) ----------

    @Test
    fun elTonoTieneLaDuracionCorrecta() {
        val samples = SoundSynth.tone(440f, 440f, durationMs = 100)
        assertEquals(SoundSynth.SAMPLE_RATE / 10, samples.size)
    }

    @Test
    fun elVolumenNoSeSaturaYTerminaEnSilencio() {
        val samples = SoundSynth.tone(440f, 880f, 200, volume = 0.4f)
        val max = samples.maxOf { abs(it.toInt()) }
        assertTrue(max <= (0.4f * Short.MAX_VALUE).toInt() + 1)
        assertTrue(abs(samples.last().toInt()) < 200) // se apaga suave, sin "clic"
    }

    @Test
    fun todosLosSonidosDelJuegoSeGeneran() {
        val sonidos = listOf(
            SoundSynth.shot(), SoundSynth.hit(), SoundSynth.explosion(), SoundSynth.powerUp(),
            SoundSynth.playerHit(), SoundSynth.levelUp(), SoundSynth.bossAppears(),
            SoundSynth.bossDefeated(), SoundSynth.gameOver(), SoundSynth.victory()
        )
        assertTrue(sonidos.all { it.isNotEmpty() })
        // Los efectos son cortos (menos de 2 s) para no afectar el rendimiento
        assertTrue(sonidos.all { it.size < SoundSynth.SAMPLE_RATE * 2 })
    }

    @Test
    fun laMusicaDuraVariosSegundos() {
        val music = SoundSynth.music()
        val segundos = music.size.toFloat() / SoundSynth.SAMPLE_RATE
        assertTrue(segundos in 4f..10f)
    }
}
