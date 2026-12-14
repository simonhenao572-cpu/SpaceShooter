package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Boss
import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.EnemyBullet
import com.example.game3231102.Game.model.Player
import kotlin.math.sqrt

/**
 * Movimiento, ataques y daño del jefe final (HU-09 T02, T04, T05 y T06).
 */
class BossController(
    private val collisions: CollisionController = CollisionController(),
    /** Permite desactivar los ataques (solo para pruebas de otras partes del combate). */
    private val attacksEnabled: Boolean = true
) {

    /** Resultado de un frame del jefe. */
    data class BossUpdate(val boss: Boss, val newBullets: List<EnemyBullet>)

    /** El jefe aparece arriba, centrado y fuera de la pantalla (T09). */
    fun spawn(canvasWidth: Float): Boss =
        Boss(x = (canvasWidth - Boss.WIDTH) / 2f, y = -Boss.HEIGHT)

    /** Velocidad horizontal según la fase: cada fase es más rápida (T05). */
    fun speedFor(phase: Int): Float = when (phase) {
        1 -> 2f
        2 -> 3.5f
        else -> 5f
    }

    /** Tiempo entre ataques según la fase. */
    fun attackIntervalFor(phase: Int): Long = when (phase) {
        1 -> 1300L
        2 -> 1000L
        else -> 750L
    }

    /** Mueve al jefe y decide si ataca en este frame. */
    fun update(boss: Boss, canvasWidth: Float, player: Player?, elapsedMs: Long): BossUpdate {
        // 1. Entrada: baja hasta su posición sin atacar
        if (boss.entering) {
            val y = (boss.y + 2f).coerceAtMost(Boss.TARGET_Y)
            return BossUpdate(boss.copy(y = y, entering = y < Boss.TARGET_Y), emptyList())
        }

        // 2. Movimiento de lado a lado, más rápido en cada fase
        val maxX = (canvasWidth - boss.width).coerceAtLeast(0f)
        val direction = if (boss.vx >= 0f) 1f else -1f
        var vx = speedFor(boss.phase) * direction
        var x = boss.x + vx
        if (x <= 0f || x >= maxX) vx = -vx
        x = x.coerceIn(0f, maxX)

        // 3. Ataque según la fase
        var timer = boss.attackTimerMs + elapsedMs
        var bullets = emptyList<EnemyBullet>()
        if (timer >= attackIntervalFor(boss.phase)) {
            timer = 0L
            if (attacksEnabled) bullets = attack(boss.copy(x = x), player)
        }
        return BossUpdate(boss.copy(x = x, vx = vx, attackTimerMs = timer), bullets)
    }

    /**
     * Patrones de ataque (T04):
     * - Fase 1: un disparo recto.
     * - Fase 2: abanico de 3 disparos.
     * - Fase 3: disparo dirigido a la nave + abanico de 5.
     */
    fun attack(boss: Boss, player: Player?): List<EnemyBullet> {
        val cx = boss.x + boss.width / 2f - 6f
        val cy = boss.y + boss.height
        return when (boss.phase) {
            1 -> listOf(EnemyBullet(cx, cy, 0f, 7f))
            2 -> listOf(-3f, 0f, 3f).map { EnemyBullet(cx, cy, it, 8f) }
            else -> {
                val spread = listOf(-4f, -2f, 0f, 2f, 4f).map { EnemyBullet(cx, cy, it, 8f) }
                spread + listOfNotNull(player?.let { aimedAt(cx, cy, it, speed = 10f) })
            }
        }
    }

    /** Disparo que va directo hacia el centro de la nave. */
    fun aimedAt(fromX: Float, fromY: Float, player: Player, speed: Float): EnemyBullet {
        val dx = player.x + player.width / 2f - fromX
        val dy = player.y + player.height / 2f - fromY
        val length = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        return EnemyBullet(fromX, fromY, dx / length * speed, dy / length * speed)
    }

    fun moveBullet(b: EnemyBullet): EnemyBullet = b.copy(x = b.x + b.vx, y = b.y + b.vy)

    fun isOutOfScreen(b: EnemyBullet, width: Float, height: Float): Boolean =
        b.y > height || b.y + b.height < 0f || b.x > width || b.x + b.width < 0f

    /** Resultado de los impactos de los proyectiles del jugador en el jefe. */
    data class BossHitResult(val boss: Boss, val remainingBullets: List<Bullet>, val hits: Int)

    /**
     * Cada proyectil que toca al jefe le quita 1 de vida, o 3 si toca el
     * punto débil (T06). Mientras entra no recibe daño.
     */
    fun applyHits(boss: Boss, bullets: List<Bullet>): BossHitResult {
        if (boss.entering) return BossHitResult(boss, bullets, 0)
        var health = boss.health
        var hits = 0
        val remaining = mutableListOf<Bullet>()
        for (bullet in bullets) {
            if (health > 0 && collisions.intersects(bullet, boss)) {
                health -= if (collisions.intersects(bullet, boss.weakPoint)) WEAK_POINT_DAMAGE else 1
                hits++
            } else {
                remaining += bullet
            }
        }
        return BossHitResult(boss.copy(health = health.coerceAtLeast(0)), remaining, hits)
    }

    companion object {
        const val WEAK_POINT_DAMAGE = 3
        /** Recompensa al derrotar al jefe (T08). */
        const val REWARD_POINTS = 1000
    }
}
