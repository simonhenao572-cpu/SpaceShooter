package com.example.game3231102.Game.model

import com.example.game3231102.Game.utils.GameConstants

/**
 * Enemigo. (x, y) es la esquina superior izquierda de su rectángulo.
 */
data class Enemy(
    override val x: Float = 0f,
    override val y: Float = 0f,
    override val width: Float = GameConstants.ENEMY_WIDTH,
    override val height: Float = GameConstants.ENEMY_HEIGHT
) : Collidable
