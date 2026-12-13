package com.example.game3231102.Game.model

import com.example.game3231102.Game.utils.GameConstants

/**
 * Nave del jugador. (x, y) es la esquina superior izquierda
 * del rectángulo que ocupa la nave.
 */
data class Player(
    override val x: Float = 0f,
    override val y: Float = 0f,
    override val width: Float = GameConstants.PLAYER_WIDTH,
    override val height: Float = GameConstants.PLAYER_HEIGHT
) : Collidable
