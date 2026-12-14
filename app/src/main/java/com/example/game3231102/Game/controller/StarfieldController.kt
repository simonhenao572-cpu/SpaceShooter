package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Star
import kotlin.random.Random

/**
 * Fondo de estrellas en movimiento (HU-11 T01).
 * Usa una cantidad fija de estrellas que se "reciclan" al salir por abajo,
 * así no se crean objetos nuevos cada frame (T07: optimizar recursos).
 */
class StarfieldController(
    private val random: Random = Random.Default,
    val starCount: Int = DEFAULT_STAR_COUNT
) {

    fun create(width: Float, height: Float): List<Star> =
        List(starCount) { newStar(width, random.nextFloat() * height) }

    /** Mueve cada estrella hacia abajo; la que sale vuelve a aparecer arriba. */
    fun move(stars: List<Star>, width: Float, height: Float): List<Star> =
        stars.map { star ->
            val y = star.y + star.speed
            if (y > height) newStar(width, 0f) else star.copy(y = y)
        }

    private fun newStar(width: Float, y: Float): Star {
        val depth = random.nextFloat() // 0 = lejos, 1 = cerca
        return Star(
            x = random.nextFloat() * width,
            y = y,
            speed = 0.5f + depth * 3f,
            radius = 1f + depth * 2f,
            alpha = 0.3f + depth * 0.7f
        )
    }

    companion object {
        const val DEFAULT_STAR_COUNT = 70
    }
}
