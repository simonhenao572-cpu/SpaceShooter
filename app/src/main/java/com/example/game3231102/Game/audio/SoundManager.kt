package com.example.game3231102.Game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.game3231102.Game.model.GameEvent

/**
 * Reproduce los efectos de sonido y la música (HU-11 T04, T05 y T06).
 *
 * Optimización (T07):
 * - Todos los sonidos se generan y cargan UNA sola vez al iniciar (AudioTrack en modo estático).
 * - El disparo tiene un límite de frecuencia para no saturar el audio con el modo automático.
 */
class SoundManager {

    /** Interruptores de audio (T06); son observables para la pantalla de configuración. */
    var musicEnabled by mutableStateOf(true)
        private set
    var effectsEnabled by mutableStateOf(true)
        private set

    private val effects: Map<GameEvent, AudioTrack?> = mapOf(
        GameEvent.SHOT to SoundSynth.shot(),
        GameEvent.ENEMY_HIT to SoundSynth.hit(),
        GameEvent.EXPLOSION to SoundSynth.explosion(),
        GameEvent.POWER_UP to SoundSynth.powerUp(),
        GameEvent.PLAYER_HIT to SoundSynth.playerHit(),
        GameEvent.LEVEL_UP to SoundSynth.levelUp(),
        GameEvent.BOSS_APPEARS to SoundSynth.bossAppears(),
        GameEvent.BOSS_DEFEATED to SoundSynth.bossDefeated(),
        GameEvent.GAME_OVER to SoundSynth.gameOver(),
        GameEvent.VICTORY to SoundSynth.victory()
    ).mapValues { (_, samples) -> buildTrack(samples, loop = false) }

    private val music: AudioTrack? = buildTrack(SoundSynth.music(), loop = true)
    private var musicPlaying = false
    private var lastShotSoundAt = 0L

    /** Reproduce el sonido de cada evento del frame. */
    fun play(events: List<GameEvent>) {
        if (!effectsEnabled) return
        for (event in events.toSet()) {
            if (event == GameEvent.SHOT) {
                val now = SystemClock.uptimeMillis()
                if (now - lastShotSoundAt < MIN_SHOT_SOUND_GAP_MS) continue
                lastShotSoundAt = now
            }
            effects[event]?.let { restart(it) }
        }
    }

    /** Enciende o apaga la música según si se está jugando y si está activada. */
    fun updateMusic(playing: Boolean) {
        val shouldPlay = playing && musicEnabled
        val track = music ?: return
        try {
            if (shouldPlay && !musicPlaying) {
                track.play()
                musicPlaying = true
            } else if (!shouldPlay && musicPlaying) {
                track.pause()
                musicPlaying = false
            }
        } catch (e: IllegalStateException) {
            musicPlaying = false
        }
    }

    fun changeMusic(enabled: Boolean) {
        musicEnabled = enabled
    }

    fun changeEffects(enabled: Boolean) {
        effectsEnabled = enabled
    }

    /** Libera el audio al cerrar la pantalla. */
    fun release() {
        (effects.values + music).filterNotNull().forEach {
            try {
                it.stop()
            } catch (_: IllegalStateException) {
            }
            it.release()
        }
    }

    private fun restart(track: AudioTrack) {
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            track.reloadStaticData()
            track.play()
        } catch (_: IllegalStateException) {
            // Si el sistema no puede reproducir en este momento, el juego sigue sin sonido.
        }
    }

    private fun buildTrack(samples: ShortArray, loop: Boolean): AudioTrack? = try {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(
                        if (loop) AudioAttributes.CONTENT_TYPE_MUSIC else AudioAttributes.CONTENT_TYPE_SONIFICATION
                    )
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SoundSynth.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
        track.write(samples, 0, samples.size)
        if (loop) track.setLoopPoints(0, samples.size, -1)
        track
    } catch (e: Exception) {
        null // sin audio disponible (por ejemplo en algunas pruebas)
    }

    companion object {
        const val MIN_SHOT_SOUND_GAP_MS = 90L
    }
}
