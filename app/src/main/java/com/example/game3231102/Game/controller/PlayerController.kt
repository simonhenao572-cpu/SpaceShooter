package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Player

class PlayerController {
    fun moveTo(
        player: Player,
        x: Float,
        y: Float,
        canvasWidth: Float,
        canvasHeight: Float
    ): Player{
        val shipWidth = 60f
        val shipHeight = 50f
        // Ajustar la posición de la nave dentro de los limites del área de juego
        val maxX = (canvasWidth - shipWidth).coerceAtLeast(0f)
        val maxY = (canvasHeight - shipHeight).coerceAtLeast(0f)
        // Restringir la posición de la nave dentro del área de juego
        val limitedx = x.coerceIn(0f,maxX)
        val limitedy = y.coerceIn(0f,maxY)
        return player.copy(
            x=limitedx,
            y=limitedy
        )
    }
}