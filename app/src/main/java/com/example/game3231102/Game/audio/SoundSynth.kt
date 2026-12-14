package com.example.game3231102.Game.audio

import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Genera sonidos "retro" con matemáticas (ondas), sin archivos de audio (HU-11 T04 y T05).
 * Es Kotlin puro: no depende de Android y se puede probar con pruebas unitarias.
 */
object SoundSynth {

    const val SAMPLE_RATE = 22_050

    enum class Wave { SQUARE, SINE, NOISE }

    /**
     * Un tono que va de [startHz] a [endHz] durante [durationMs], con volumen que se apaga
     * al final para que no "chasquee".
     */
    fun tone(
        startHz: Float,
        endHz: Float,
        durationMs: Int,
        volume: Float = 0.4f,
        wave: Wave = Wave.SQUARE,
        random: Random = Random(1)
    ): ShortArray {
        val total = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(total)
        var phase = 0.0
        for (i in 0 until total) {
            val t = i.toFloat() / total
            val freq = startHz + (endHz - startHz) * t
            phase += 2 * PI * freq / SAMPLE_RATE
            val raw = when (wave) {
                Wave.SINE -> sin(phase)
                Wave.SQUARE -> if (sin(phase) >= 0) 1.0 else -1.0
                Wave.NOISE -> random.nextDouble(-1.0, 1.0)
            }
            val envelope = (1f - t) * (if (i < 50) i / 50f else 1f) // ataque corto y caída
            out[i] = (raw * envelope * volume * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /** Une varios fragmentos uno detrás de otro. */
    fun concat(vararg parts: ShortArray): ShortArray {
        val out = ShortArray(parts.sumOf { it.size })
        var pos = 0
        for (p in parts) {
            p.copyInto(out, pos)
            pos += p.size
        }
        return out
    }

    /** Melodía de fondo simple (se repite en bucle). Notas en Hz; 0 = silencio. */
    fun melody(notes: List<Float>, noteMs: Int, volume: Float = 0.12f): ShortArray =
        concat(*notes.map { hz ->
            if (hz <= 0f) ShortArray(SAMPLE_RATE * noteMs / 1000)
            else tone(hz, hz, noteMs, volume, Wave.SQUARE)
        }.toTypedArray())

    // Sonidos del juego ----------------------------------------------------

    fun shot() = tone(1200f, 400f, 80, 0.25f)
    fun hit() = tone(500f, 300f, 60, 0.3f)
    fun explosion() = tone(400f, 60f, 350, 0.5f, Wave.NOISE)
    fun powerUp() = concat(tone(500f, 500f, 70), tone(700f, 700f, 70), tone(1000f, 1000f, 120))
    fun playerHit() = tone(300f, 80f, 300, 0.5f, Wave.SQUARE)
    fun levelUp() = concat(tone(523f, 523f, 100), tone(659f, 659f, 100), tone(784f, 784f, 200))
    fun bossAppears() = concat(tone(120f, 80f, 400, 0.5f), tone(120f, 80f, 400, 0.5f))
    fun bossDefeated() = concat(tone(300f, 40f, 600, 0.6f, Wave.NOISE), levelUp())
    fun gameOver() = concat(tone(392f, 392f, 200), tone(330f, 330f, 200), tone(262f, 200f, 500))
    fun victory() = concat(levelUp(), tone(1046f, 1046f, 400))

    /** Música de fondo: arpegio en La menor de 8 compases cortos. */
    fun music(): ShortArray = melody(
        listOf(
            220f, 262f, 330f, 262f, 220f, 262f, 330f, 392f,
            196f, 247f, 294f, 247f, 196f, 247f, 294f, 330f,
            175f, 220f, 262f, 220f, 175f, 220f, 262f, 294f,
            165f, 208f, 247f, 208f, 165f, 208f, 247f, 0f
        ),
        noteMs = 180
    )
}
