package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Score
import com.example.game3231102.Game.utils.GameConstants

/**
 * Reglas de la puntuación: sumar puntos, registrar el resultado final,
 * actualizar el récord y mantener la tabla de mejores puntuaciones.
 */
class ScoreController(
    private val rankingSize: Int = GameConstants.RANKING_SIZE
) {

    /** Suma los puntos de los enemigos destruidos (T03). */
    fun addPointsFor(score: Score, destroyed: List<Enemy>): Score {
        if (destroyed.isEmpty()) return score
        return score.copy(current = score.current + destroyed.sumOf { it.points })
    }

    /** Suma puntos extra, por ejemplo la recompensa del jefe (HU-09 T08). */
    fun addBonus(score: Score, points: Int): Score = score.copy(current = score.current + points)

    /**
     * Registra la puntuación final de una partida (T05), actualiza el récord (T06)
     * y la tabla de clasificación (T07).
     */
    fun registerFinalScore(score: Score): Score {
        val final = score.current
        val isNewRecord = final > score.best
        val ranking = (score.ranking + final)
            .sortedDescending()
            .take(rankingSize)
        return score.copy(
            best = maxOf(score.best, final),
            ranking = ranking,
            lastFinal = final,
            isNewRecord = isNewRecord
        )
    }

    /** Marcador en cero para una partida nueva, conservando récord y clasificación. */
    fun resetForNewGame(score: Score): Score = score.copy(
        current = 0,
        lastFinal = null,
        isNewRecord = false
    )
}
