package com.example.game3231102.Game.model

/**
 * Estrella del fondo animado (HU-11 T01). Las más rápidas se ven más grandes y
 * brillantes, lo que da sensación de profundidad (efecto parallax).
 */
data class Star(
    val x: Float,
    val y: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float
)
