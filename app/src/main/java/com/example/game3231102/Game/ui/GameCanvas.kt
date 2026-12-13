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
import com.example.game3231102.Game.model.Bullet
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Explosion
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.Player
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
        // Mientras es invulnerable la nave parpadea (HU-04 T04).
        val blinkOff = state.isInvulnerable &&
            (state.invulnerableMs / GameConstants.INVULNERABILITY_BLINK_MS) % 2L == 0L
        state.player?.let { if (!blinkOff) drawPlayer(it) }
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

private fun DrawScope.drawBullet(bullet: Bullet) {
    drawRect(
        color = Color.Yellow,
        topLeft = Offset(bullet.x, bullet.y),
        size = Size(bullet.width, bullet.height)
    )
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
}
