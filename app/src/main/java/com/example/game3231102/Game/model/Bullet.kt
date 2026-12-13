package com.example.game3231102.Game.model

import com.example.game3231102.Game.utils.GameConstants

/**
 * Proyectil disparado por la nave.
 * (x, y) es la esquina superior izquierda; speed son píxeles por frame hacia arriba.
 */
data class Bullet(
    override val x: Float,
    override val y: Float,
    override val width: Float = GameConstants.BULLET_WIDTH,
    override val height: Float = GameConstants.BULLET_HEIGHT,
    val speed: Float = GameConstants.BULLET_SPEED,
    val active: Boolean = true
) : Collidable
