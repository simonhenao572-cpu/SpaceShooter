package com.example.game3231102.Game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import com.example.game3231102.Game.model.Boss
import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.EnemyBullet
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Explosion
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.model.PowerUp
import com.example.game3231102.Game.model.PowerUpType
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game3231102.Game.utils.GameConstants

/**
 * Solo dibuja el estado que recibe y avisa los gestos del jugador.
 * No contiene lógica del juego.
 */
@Composable
fun GameCanvas(
    state: GameState,
    onCanvasSizeChanged: (width: Float, height: Float) -> Unit,
    onPlayerDrag: (dragX: Float, dragY: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    // Siempre usa la versión más reciente del callback sin reiniciar el gesto.
    val currentOnPlayerDrag by rememberUpdatedState(onPlayerDrag)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    currentOnPlayerDrag(dragAmount.x, dragAmount.y)
                }
            }
            .onSizeChanged { size ->
                onCanvasSizeChanged(size.width.toFloat(), size.height.toFloat())
            }
    ) {
        drawRect(color = Color.Black, size = size)
        // Fondo de estrellas en movimiento (HU-11 T01)
        state.stars.forEach { star ->
            drawCircle(
                color = Color.White.copy(alpha = star.alpha),
                radius = star.radius,
                center = Offset(star.x, star.y)
            )
        }
        // Mientras es invulnerable la nave parpadea (HU-04 T04).
        val blinkOff = state.isInvulnerable &&
            (state.invulnerableMs / GameConstants.INVULNERABILITY_BLINK_MS) % 2L == 0L
        state.player?.let { if (!blinkOff) drawPlayer(it) }
        // Destello al disparar (HU-11 T02)
        if (state.muzzleFlashMs > 0L) state.player?.let { drawMuzzleFlash(it) }
        // Escudo activo (HU-08)
        if (state.hasEffect(PowerUpType.SHIELD)) state.player?.let { drawShield(it) }
        state.powerUps.forEach { drawPowerUp(it) }
        // Jefe final y sus disparos (HU-09)
        state.boss?.let { drawBoss(it) }
        state.enemyBullets.forEach { drawEnemyBullet(it) }
        state.enemies.forEach { drawEnemy(it) }
        state.bullets.forEach { drawBullet(it) }
        state.explosions.forEach { drawExplosion(it) }
    }
}

private fun DrawScope.drawPlayer(player: Player) {
    val shipPath = Path().apply {
        moveTo(player.x + player.width / 2f, player.y)
        lineTo(player.x + player.width, player.y + player.height)
        lineTo(player.x, player.y + player.height)
        close()
    }
    drawPath(path = shipPath, color = Color.Blue)
}

/** Cada tipo tiene su color; los que tienen más de 1 de vida muestran una barra (HU-06). */
private fun DrawScope.drawEnemy(enemy: Enemy) {
    val baseColor = Color(enemy.type.color)
    drawRect(
        color = baseColor,
        topLeft = Offset(enemy.x, enemy.y),
        size = Size(enemy.width, enemy.height)
    )
    if (enemy.maxHealth > 1) {
        val barHeight = 6f
        val ratio = enemy.health.toFloat() / enemy.maxHealth
        drawRect(
            color = Color.DarkGray,
            topLeft = Offset(enemy.x, enemy.y - barHeight - 2f),
            size = Size(enemy.width, barHeight)
        )
        drawRect(
            color = Color.Green,
            topLeft = Offset(enemy.x, enemy.y - barHeight - 2f),
            size = Size(enemy.width * ratio, barHeight)
        )
    }
}

/** Proyectil con un halo alrededor para que se vea "brillante" (HU-11 T02). */
private fun DrawScope.drawBullet(bullet: Bullet) {
    drawRect(
        color = Color.Yellow.copy(alpha = 0.25f),
        topLeft = Offset(bullet.x - 4f, bullet.y - 4f),
        size = Size(bullet.width + 8f, bullet.height + 8f)
    )
    drawRect(
        color = Color.Yellow,
        topLeft = Offset(bullet.x, bullet.y),
        size = Size(bullet.width, bullet.height)
    )
    drawRect(
        color = Color.White,
        topLeft = Offset(bullet.x + bullet.width * 0.25f, bullet.y),
        size = Size(bullet.width * 0.5f, bullet.height * 0.5f)
    )
}

/** Pequeño destello en la punta de la nave. */
private fun DrawScope.drawMuzzleFlash(player: Player) {
    val tip = Offset(player.x + player.width / 2f, player.y)
    drawCircle(color = Color(0xFFFFF59D).copy(alpha = 0.8f), radius = 14f, center = tip)
    drawCircle(color = Color.White, radius = 6f, center = tip)
}

/** Círculo naranja que crece y se desvanece (HU-03 T08). */
private fun DrawScope.drawExplosion(explosion: Explosion) {
    val alpha = 1f - explosion.progress
    val radius = GameConstants.EXPLOSION_MAX_RADIUS * (0.3f + 0.7f * explosion.progress)
    drawCircle(
        color = Color(0xFFFF9800).copy(alpha = alpha),
        radius = radius,
        center = Offset(explosion.centerX, explosion.centerY)
    )
    drawCircle(
        color = Color.Yellow.copy(alpha = alpha),
        radius = radius * 0.5f,
        center = Offset(explosion.centerX, explosion.centerY)
    )
    // HU-11 T03: chispas que salen en 8 direcciones
    val center = Offset(explosion.centerX, explosion.centerY)
    for (i in 0 until 8) {
        val angle = i * (Math.PI / 4).toFloat()
        val dir = Offset(kotlin.math.cos(angle), kotlin.math.sin(angle))
        drawLine(
            color = Color.White.copy(alpha = alpha),
            start = center + dir * (radius * 0.8f),
            end = center + dir * (radius * 1.4f),
            strokeWidth = 3f
        )
    }
}

/** Mejora que cae: círculo de color con borde blanco (HU-08 T04). */
private fun DrawScope.drawPowerUp(powerUp: PowerUp) {
    val center = Offset(powerUp.x + powerUp.width / 2f, powerUp.y + powerUp.height / 2f)
    val radius = powerUp.width / 2f
    drawCircle(color = Color(powerUp.type.color), radius = radius, center = center)
    drawCircle(color = Color.White, radius = radius, center = center, style = Stroke(width = 3f))
    drawCircle(color = Color.White, radius = radius * 0.3f, center = center)
}

/** Burbuja azul alrededor de la nave mientras dura el escudo. */
private fun DrawScope.drawShield(player: Player) {
    drawCircle(
        color = Color(0xFF2979FF).copy(alpha = 0.35f),
        radius = player.width * 0.85f,
        center = Offset(player.x + player.width / 2f, player.y + player.height / 2f)
    )
}

/** Jefe: cuerpo que cambia de color por fase, núcleo (punto débil) y barra de vida (HU-09). */
private fun DrawScope.drawBoss(boss: Boss) {
    val bodyColor = when (boss.phase) {
        1 -> Color(0xFF7B1FA2)
        2 -> Color(0xFFD84315)
        else -> Color(0xFFB71C1C)
    }
    // Alas
    val wings = Path().apply {
        moveTo(boss.x, boss.y + boss.height * 0.3f)
        lineTo(boss.x + boss.width, boss.y + boss.height * 0.3f)
        lineTo(boss.x + boss.width * 0.8f, boss.y + boss.height)
        lineTo(boss.x + boss.width * 0.2f, boss.y + boss.height)
        close()
    }
    drawPath(path = wings, color = bodyColor)
    drawRect(
        color = bodyColor.copy(alpha = 0.8f),
        topLeft = Offset(boss.x + boss.width * 0.25f, boss.y),
        size = Size(boss.width * 0.5f, boss.height * 0.6f)
    )
    // Punto débil: núcleo amarillo
    val core = boss.weakPoint
    drawCircle(
        color = Color.Yellow,
        radius = core.width / 2f,
        center = Offset(core.x + core.width / 2f, core.y + core.height / 2f)
    )
    // Barra de vida independiente (T03)
    val barTop = (boss.y - 18f).coerceAtLeast(4f)
    drawRect(color = Color.DarkGray, topLeft = Offset(boss.x, barTop), size = Size(boss.width, 10f))
    drawRect(
        color = when (boss.phase) { 1 -> Color.Green; 2 -> Color.Yellow; else -> Color.Red },
        topLeft = Offset(boss.x, barTop),
        size = Size(boss.width * boss.healthRatio, 10f)
    )
}

private fun DrawScope.drawEnemyBullet(bullet: EnemyBullet) {
    drawCircle(
        color = Color(0xFFFF1744),
        radius = bullet.width / 2f,
        center = Offset(bullet.x + bullet.width / 2f, bullet.y + bullet.height / 2f)
    )
}
