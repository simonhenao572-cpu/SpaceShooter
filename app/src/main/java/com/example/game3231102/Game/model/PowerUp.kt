package com.example.game3231102.Game.model

/**
 * Tipos de mejora (HU-08 T02).
 *
 * @param durationMs cuánto dura el efecto; 0 = efecto instantáneo.
 * @param label texto corto para el HUD y para dibujar el objeto.
 * @param color color ARGB del objeto que cae.
 */
enum class PowerUpType(val label: String, val durationMs: Long, val color: Long) {
    DOUBLE_SHOT("x2", 8_000L, 0xFF00E5FF),
    SHIELD("ESC", 6_000L, 0xFF2979FF),
    RAPID_FIRE("RÁP", 8_000L, 0xFFFFEA00),
    EXTRA_LIFE("+1", 0L, 0xFFFF4081)
}

/**
 * Objeto especial que cae y la nave puede recoger (HU-08 T01).
 */
data class PowerUp(
    override val x: Float,
    override val y: Float,
    val type: PowerUpType,
    override val width: Float = SIZE,
    override val height: Float = SIZE,
    val speed: Float = 3f
) : Collidable {
    companion object {
        const val SIZE = 34f
    }
}
