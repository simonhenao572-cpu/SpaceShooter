package com.example.game3231102.Game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.game3231102.Game.model.Player
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.pointerInput
import com.example.game3231102.Game.model.Enemy
@Composable
fun GameCanvas(
    player: Player?,
    enemies: List<Enemy>,
    onCanvasSizeChanged: (width: Float, height: Float) -> Unit,
    onPlayerDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(player){
                detectDragGestures{change, dragAmount ->
                    change.consume()
                    onPlayerDrag(dragAmount.x, dragAmount.y)
                }
            }
            .onSizeChanged{size: IntSize->
                onCanvasSizeChanged(size.width.toFloat(),
                    size.height.toFloat())
            }
    ) {
        // Dibujar el fondo del area de juego
        drawRect(
            color = Color.Black,
            size = size
        )
        //Dibujar la nave como un rectangulo  provisional
        player?.let {
                ship ->
            val shipWidth=60f
            val shipHeight=50f
            val shipPath = Path().apply {
                moveTo(
                    x = ship.x + shipWidth / 2f,
                    y = ship.y
                )
                lineTo(
                    x = ship.x + shipWidth,
                    y = ship.y + shipHeight
                )
                lineTo(
                    x = ship.x,
                    y = ship.y + shipHeight
                )
                close()
            }
            drawPath(
                path = shipPath,
                color = Color.Blue
            )
        }
        enemies.forEach { enemy ->
            drawRect(
                color = Color.Red,
                topLeft = Offset(enemy.x, enemy.y),
                size = Size(enemy.width, enemy.height)
            )
        }


    }
}