package com.example.game3231102.Game

import com.example.game3231102.Game.controller.BossController
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.manager.LevelManager
import com.example.game3231102.Game.model.Boss
import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.utils.GameConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la HU-09: jefe final.
 */
class HU09JefeFinalTest {

    private val width = 1080f
    private val height = 1920f
    private val frame = GameConstants.FRAME_DELAY_MS
    private val bosses = BossController()

    /** Jefe ya posicionado (sin animación de entrada). */
    private fun bossListo(health: Int = Boss.MAX_HEALTH) =
        Boss(x = 400f, y = Boss.TARGET_Y, entering = false, health = health)

    @Test
    fun elJefeTieneBarraDeVidaYFasesSegunSuVida() {
        assertEquals(1, bossListo(Boss.MAX_HEALTH).phase)
        assertEquals(2, bossListo(Boss.MAX_HEALTH / 2).phase)
        assertEquals(3, bossListo(Boss.MAX_HEALTH / 4).phase)
        assertEquals(0.5f, bossListo(Boss.MAX_HEALTH / 2).healthRatio)
    }

    @Test
    fun elJefeEntraDesdeArribaSinRecibirDanio() {
        var boss = bosses.spawn(width)
        assertTrue(boss.y < 0f)
        assertTrue(boss.entering)
        // Mientras entra no recibe daño
        val r = bosses.applyHits(boss, listOf(Bullet(x = boss.x + 10f, y = boss.y + 10f)))
        assertEquals(boss.maxHealth, r.boss.health)
        // Termina de entrar en su posición
        repeat(200) { boss = bosses.update(boss, width, null, frame).boss }
        assertFalse(boss.entering)
        assertEquals(Boss.TARGET_Y, boss.y)
    }

    @Test
    fun cadaFaseTieneUnPatronDeAtaqueDistinto() {
        val player = Player(x = 500f, y = 1800f)
        assertEquals(1, bosses.attack(bossListo(Boss.MAX_HEALTH), player).size)
        assertEquals(3, bosses.attack(bossListo(Boss.MAX_HEALTH / 2), player).size)
        assertEquals(6, bosses.attack(bossListo(Boss.MAX_HEALTH / 4), player).size)
    }

    @Test
    fun cadaFaseEsMasRapidaYAtacaMasSeguido() {
        assertTrue(bosses.speedFor(2) > bosses.speedFor(1))
        assertTrue(bosses.speedFor(3) > bosses.speedFor(2))
        assertTrue(bosses.attackIntervalFor(3) < bosses.attackIntervalFor(1))
    }

    @Test
    fun elDisparoDirigidoVaHaciaLaNave() {
        val player = Player(x = 100f, y = 1800f)
        val b = bosses.aimedAt(500f, 200f, player, speed = 10f)
        assertTrue(b.vx < 0f) // la nave está a la izquierda
        assertTrue(b.vy > 0f) // y abajo
    }

    @Test
    fun elPuntoDebilRecibeDanioAdicional() {
        val boss = bossListo()
        val core = boss.weakPoint
        val enElNucleo = bosses.applyHits(boss, listOf(Bullet(x = core.x + 2f, y = core.y + 2f)))
        val enElBorde = bosses.applyHits(boss, listOf(Bullet(x = boss.x + 2f, y = boss.y + 2f)))
        assertEquals(boss.health - BossController.WEAK_POINT_DAMAGE, enElNucleo.boss.health)
        assertEquals(boss.health - 1, enElBorde.boss.health)
        assertEquals(0, enElNucleo.remainingBullets.size) // el proyectil desaparece
    }

    @Test
    fun elJefeEsDerrotadoCuandoSuVidaLlegaACero() {
        val boss = bossListo(health = 1)
        val r = bosses.applyHits(boss, listOf(Bullet(x = boss.x + 2f, y = boss.y + 2f)))
        assertTrue(r.boss.isDefeated)
    }

    /** Partida corta: un nivel que se supera con 30 puntos, enemigos básicos. */
    private fun partidaCorta(bossController: BossController) = GameManager(
        enemyController = EnemyController(EnemyFactory(spawnTable = mapOf(EnemyType.BASIC to 1))),
        levelManager = LevelManager(listOf(LevelManager.DEFAULT_LEVELS.first().copy(scoreToComplete = 30))),
        bossController = bossController
    ).apply {
        onCanvasSizeChanged(width, height)
        startGame()
        toggleAutoFire()
    }

    /** La nave se coloca debajo del jefe (o del enemigo más bajo) y dispara sola. */
    private fun GameManager.jugar(hasta: () -> Boolean) {
        var guard = 0
        while (!hasta() && state.status == GameStatus.PLAYING && guard++ < 20_000) {
            val player = state.player!!
            val targetX = state.boss?.let { it.x + it.width / 2f }
                ?: state.enemies.maxByOrNull { it.y }?.let { it.x + it.width / 2f }
            if (targetX != null) {
                onPlayerDrag((targetX - player.width / 2f - player.x) / GameConstants.DRAG_SENSITIVITY, 0f)
            }
            update(frame)
        }
    }

    @Test
    fun elJefeApareceAlSuperarElUltimoNivelConAviso() {
        val manager = partidaCorta(BossController())
        manager.jugar { manager.state.boss != null }
        assertNotNull(manager.state.boss)
        assertTrue(manager.state.bossFight)
        assertTrue(manager.state.bossWarningMs > 0L)
        assertEquals(GameStatus.PLAYING, manager.state.status)

        // Durante el combate no aparecen enemigos normales NUEVOS:
        // los que ya estaban siguen bajando, pero la cantidad nunca aumenta.
        var anterior = manager.state.enemies.size
        repeat(200) {
            manager.update(frame)
            assertTrue(manager.state.enemies.size <= anterior)
            anterior = manager.state.enemies.size
        }
    }

    @Test
    fun derrotarAlJefeDaRecompensaYVictoria() {
        // Sin ataques del jefe para que la prueba no dependa de esquivar
        val manager = partidaCorta(BossController(attacksEnabled = false))
        manager.jugar { manager.state.boss != null }
        val puntosAntes = manager.state.score.current
        manager.jugar { manager.state.status != GameStatus.PLAYING }

        assertEquals(GameStatus.VICTORY, manager.state.status)
        assertTrue(manager.state.bossDefeated)
        assertNull(manager.state.boss)
        assertTrue(manager.state.score.current >= puntosAntes + BossController.REWARD_POINTS)
    }

    @Test
    fun losDisparosDelJefeQuitanVidas() {
        val manager = partidaCorta(BossController())
        manager.jugar { manager.state.boss != null }
        manager.toggleAutoFire() // deja de disparar: solo recibe los ataques
        val vidas = manager.state.lives
        manager.jugar { manager.state.lives < vidas }
        assertTrue(manager.state.lives < vidas)
    }
}
