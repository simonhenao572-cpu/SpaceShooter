package com.example.game3231102.Game.model

/**
 * Puntuación de la partida actual y récords (HU-05 T01).
 *
 * @param current puntos de la partida en curso.
 * @param best puntuación más alta registrada.
 * @param ranking mejores puntuaciones finales, de mayor a menor.
 * @param lastFinal puntuación final de la última partida terminada.
 * @param isNewRecord true si la última partida terminada superó el récord.
 */
data class Score(
    val current: Int = 0,
    val best: Int = 0,
    val ranking: List<Int> = emptyList(),
    val lastFinal: Int? = null,
    val isNewRecord: Boolean = false
)
