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
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.Player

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
        state.player?.let { drawPlayer(it) }
        state.enemies.forEach { drawEnemy(it) }
        state.bullets.forEach { drawBullet(it) }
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

private fun DrawScope.drawEnemy(enemy: Enemy) {
    drawRect(
        color = Color.Red,
        topLeft = Offset(enemy.x, enemy.y),
        size = Size(enemy.width, enemy.height)
    )
}

private fun DrawScope.drawBullet(bullet: Bullet) {
    drawRect(
        color = Color.Yellow,
        topLeft = Offset(bullet.x, bullet.y),
        size = Size(bullet.width, bullet.height)
    )
}
