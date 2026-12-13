package com.example.game3231102.Game

import com.example.game3231102.Game.controller.CollisionController
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.EnemyFactory
import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.MovementPattern
import com.example.game3231102.Game.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Pruebas de la HU-06: enemigos con diferentes comportamientos.
 */
class HU06EnemigosTest {

    private val width = 1080f
    private val controller = EnemyController(EnemyFactory(Random(42)))

    @Test
    fun existenAlMenosTresTiposDiferenciados() {
        val types = EnemyType.values()
        assertTrue(types.size >= 3)
        // Ningún par de tipos tiene exactamente las mismas características
        val firmas = types.map { listOf(it.maxHealth, it.speed, it.points, it.movement, it.width) }
        assertEquals(firmas.size, firmas.toSet().size)
        // Están los básicos, rápidos y resistentes que pide la HU
        assertTrue(EnemyType.FAST.speed > EnemyType.BASIC.speed)
        assertTrue(EnemyType.TANK.maxHealth > EnemyType.BASIC.maxHealth)
    }

    @Test
    fun hayDiferentesPatronesDeMovimiento() {
        val patrones = EnemyType.values().map { it.movement }.toSet()
        assertEquals(MovementPattern.values().toSet(), patrones)
    }

    @Test
    fun elMovimientoVerticalSoloBaja() {
        val e = Enemy(x = 100f, y = 0f, type = EnemyType.BASIC)
        val moved = controller.move(e, width, null)
        assertEquals(100f, moved.x)
        assertEquals(EnemyType.BASIC.speed, moved.y)
    }

    @Test
    fun elMovimientoHorizontalRebotaEnLosBordes() {
        var e = Enemy(x = width - EnemyType.ZIGZAG.width - 1f, y = 0f, type = EnemyType.ZIGZAG, vx = 6f)
        e = controller.move(e, width, null)
        assertTrue(e.vx < 0f) // cambió de dirección
        assertTrue(e.x + e.width <= width)
    }

    @Test
    fun elMovimientoDiagonalCambiaXyY() {
        val e = Enemy(x = 300f, y = 100f, type = EnemyType.FAST, vx = 4f)
        val moved = controller.move(e, width, null)
        assertEquals(304f, moved.x)
        assertEquals(100f + EnemyType.FAST.speed, moved.y)
    }

    @Test
    fun elPerseguidorSeAcercaALaNave() {
        val player = Player(x = 800f, y = 1500f)
        var e = Enemy(x = 100f, y = 0f, type = EnemyType.CHASER)
        val distanciaInicial = kotlin.math.abs(player.x - e.x)
        repeat(20) { e = controller.move(e, width, player) }
        assertTrue(kotlin.math.abs(player.x - e.x) < distanciaInicial)
    }

    @Test
    fun losResistentesNecesitanVariosImpactos() {
        val collisions = CollisionController()
        var enemies = listOf(Enemy(x = 100f, y = 100f, type = EnemyType.TANK))
        repeat(EnemyType.TANK.maxHealth - 1) {
            val r = collisions.checkBulletEnemyCollisions(listOf(Bullet(x = 120f, y = 120f)), enemies)
            assertEquals(0, r.destroyedEnemies.size)
            enemies = r.remainingEnemies
        }
        assertEquals(1, enemies.first().health)
        val last = collisions.checkBulletEnemyCollisions(listOf(Bullet(x = 120f, y = 120f)), enemies)
        assertEquals(1, last.destroyedEnemies.size)
        assertEquals(0, last.remainingEnemies.size)
    }

    @Test
    fun laGeneracionNuncaSaleDeLosLimites() {
        val factory = EnemyFactory(Random(7))
        val player = Player(x = 0f, y = 1800f)
        repeat(500) {
            var e = factory.createRandom(width)
            assertTrue(e.x >= 0f && e.x + e.width <= width)
            repeat(50) {
                e = controller.move(e, width, player)
                assertTrue("${e.type} salió por los lados", e.x >= 0f && e.x + e.width <= width)
            }
        }
    }

    @Test
    fun laFabricaRespetaLaTablaDeAparicion() {
        val factory = EnemyFactory(Random(1), spawnTable = mapOf(EnemyType.TANK to 1))
        repeat(50) { assertEquals(EnemyType.TANK, factory.createRandom(width).type) }

        val mixta = EnemyFactory(Random(1))
        val tipos = (1..1000).map { mixta.randomType() }.toSet()
        assertEquals(EnemyType.values().toSet(), tipos)
    }
}
