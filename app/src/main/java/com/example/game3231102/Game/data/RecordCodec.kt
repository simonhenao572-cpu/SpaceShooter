package com.example.game3231102.Game.data

import com.example.game3231102.Game.model.GameRecord

/**
 * Convierte el historial a texto y de vuelta (HU-12 T03).
 * Formato: una partida por línea con los campos separados por ';'.
 * Es Kotlin puro, así se puede probar sin Android.
 */
object RecordCodec {

    private const val SEPARATOR = ";"

    fun encode(records: List<GameRecord>): String =
        records.joinToString("\n") { r ->
            listOf(r.dateMillis, r.score, r.level, r.enemiesDestroyed, r.durationMs, if (r.victory) 1 else 0)
                .joinToString(SEPARATOR)
        }

    /** Las líneas dañadas se ignoran en vez de cerrar la app. */
    fun decode(text: String?): List<GameRecord> {
        if (text.isNullOrBlank()) return emptyList()
        return text.lines().mapNotNull { line ->
            val p = line.split(SEPARATOR)
            if (p.size != 6) return@mapNotNull null
            try {
                GameRecord(
                    dateMillis = p[0].toLong(),
                    score = p[1].toInt(),
                    level = p[2].toInt(),
                    enemiesDestroyed = p[3].toInt(),
                    durationMs = p[4].toLong(),
                    victory = p[5] == "1"
                )
            } catch (e: NumberFormatException) {
                null
            }
        }
    }
}
