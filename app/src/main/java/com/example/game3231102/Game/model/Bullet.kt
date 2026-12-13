package com.example.game3231102.Game.model

import com.example.game3231102.Game.utils.GameConstants

/**
 * Proyectil disparado por la nave.
 * (x, y) es la esquina superior izquierda; speed son píxeles por frame hacia arriba.
 */
data class Bullet(
    val x: Float,
    val y: Float,
    val width: Float = GameConstants.BULLET_WIDTH,
    val height: Float = GameConstants.BULLET_HEIGHT,
    val speed: Float = GameConstants.BULLET_SPEED,
    val active: Boolean = true
)
