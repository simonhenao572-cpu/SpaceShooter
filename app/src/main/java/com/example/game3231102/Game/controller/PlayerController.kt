package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Player

/**
 * Reglas de movimiento de la nave.
 */
class PlayerController {

    /**
     * Mueve la nave a (x, y) sin dejar que salga del área de juego.
     */
    fun moveTo(
        player: Player,
        x: Float,
        y: Float,
        canvasWidth: Float,
        canvasHeight: Float
    ): Player {
        val maxX = (canvasWidth - player.width).coerceAtLeast(0f)
        val maxY = (canvasHeight - player.height).coerceAtLeast(0f)
        return player.copy(
            x = x.coerceIn(0f, maxX),
            y = y.coerceIn(0f, maxY)
        )
    }

    /**
     * Desplaza la nave según lo que el jugador arrastró el dedo.
     */
    fun moveBy(
        player: Player,
        dragX: Float,
        dragY: Float,
        sensitivity: Float,
        canvasWidth: Float,
        canvasHeight: Float
    ): Player = moveTo(
        player = player,
        x = player.x + dragX * sensitivity,
        y = player.y + dragY * sensitivity,
        canvasWidth = canvasWidth,
        canvasHeight = canvasHeight
    )
}
