package com.example.game3231102.Game.model

import com.example.game3231102.Game.utils.GameConstants

/**
 * Efecto visual cuando un enemigo es destruido.
 * (centerX, centerY) es el centro; ageMs es cuánto lleva en pantalla.
 */
data class Explosion(
    val centerX: Float,
    val centerY: Float,
    val ageMs: Long = 0L,
    val durationMs: Long = GameConstants.EXPLOSION_DURATION_MS
) {
    /** Avance de la animación entre 0 (empieza) y 1 (termina). */
    val progress: Float get() = (ageMs.toFloat() / durationMs).coerceIn(0f, 1f)

    val isFinished: Boolean get() = ageMs >= durationMs
}
