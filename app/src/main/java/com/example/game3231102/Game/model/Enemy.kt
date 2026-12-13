package com.example.game3231102.Game.model

import com.example.game3231102.Game.utils.GameConstants

/**
 * Enemigo. (x, y) es la esquina superior izquierda de su rectángulo.
 */
data class Enemy(
    val x: Float = 0f,
    val y: Float = 0f,
    val width: Float = GameConstants.ENEMY_WIDTH,
    val height: Float = GameConstants.ENEMY_HEIGHT
)
