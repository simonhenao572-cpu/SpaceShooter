package com.example.game3231102.Game.model

/**
 * Cualquier objeto del juego que ocupa un rectángulo y puede chocar.
 * (x, y) es la esquina superior izquierda.
 */
interface Collidable {
    val x: Float
    val y: Float
    val width: Float
    val height: Float
}
