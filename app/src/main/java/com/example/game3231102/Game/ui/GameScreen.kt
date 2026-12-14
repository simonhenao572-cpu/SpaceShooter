package com.example.game3231102.Game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3231102.Game.audio.SoundManager
import com.example.game3231102.Game.data.RecordRepository
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.GameRecord
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.utils.GameConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Pantalla del juego. Solo conecta la interfaz con GameManager:
 * no genera, mueve ni filtra objetos por su cuenta.
 *
 * Estructura (HU-10):
 * - Arriba: HUD con vidas, nivel, puntos, récord y mejoras.
 * - Centro: área de juego (Canvas) y avisos.
 * - Abajo: barra de controles (pausa, auto y disparar), fuera del área de juego.
 * - Encima de todo: menú, pausa, Game Over o victoria según el estado.
 */
@Composable
fun GameScreen(
    modifier: Modifier = Modifier
) {
    val gameManager = remember { GameManager() }
    val soundManager = remember { SoundManager() } // HU-11
    val context = LocalContext.current
    val repository = remember { RecordRepository(context) } // HU-12
    val scope = rememberCoroutineScope()
    var records by remember { mutableStateOf<List<GameRecord>>(emptyList()) }
    val state = gameManager.state

    // HU-12 T05: al abrir la app se recupera el historial y la configuración de audio
    LaunchedEffect(repository) {
        records = repository.loadRecords()
        gameManager.loadHistory(records)
        val (music, effects) = repository.loadAudioSettings()
        soundManager.changeMusic(music)
        soundManager.changeEffects(effects)
    }
    val playing = state.status == GameStatus.PLAYING

    // Libera el audio al salir de la pantalla (HU-11 T07)
    DisposableEffect(soundManager) {
        onDispose { soundManager.release() }
    }

    // Bucle del juego: cada frame le pide a GameManager que avance
    // y reproduce los sonidos de lo que pasó en ese frame (HU-11).
    LaunchedEffect(gameManager) {
        while (isActive) {
            delay(GameConstants.FRAME_DELAY_MS)
            gameManager.update(GameConstants.FRAME_DELAY_MS)
            gameManager.updateBackground()
            soundManager.play(gameManager.drainEvents())
            soundManager.updateMusic(gameManager.state.status == GameStatus.PLAYING)
            // HU-12 T04: al terminar una partida se guarda su resultado
            gameManager.drainFinishedRecord()?.let { record ->
                launch {
                    repository.saveRecord(record)
                    records = repository.loadRecords()
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // HUD (HU-10 T03): arriba y FUERA del área de juego, para no tapar enemigos ni al jefe.
            if (state.status != GameStatus.MENU) {
                Hud(
                    state = state,
                    levelGoal = gameManager.levelManager.levelConfig(state.level).scoreToComplete
                )
            }
            // Área de juego: ocupa todo el espacio menos el HUD y la barra de controles.
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                GameCanvas(
                    state = state,
                    onCanvasSizeChanged = gameManager::onCanvasSizeChanged,
                    onPlayerDrag = gameManager::onPlayerDrag,
                    modifier = Modifier.fillMaxSize()
                )

                // Avisos grandes: jefe (HU-09) o nivel (HU-07)
                val banner = when {
                    !playing -> null
                    state.bossWarningMs > 0L -> "¡JEFE FINAL!" to Color.Red
                    state.levelBannerMs > 0L -> "NIVEL ${state.level}" to Color.Cyan
                    else -> null
                }
                banner?.let { (text, color) ->
                    Text(
                        text = text,
                        modifier = Modifier.align(Alignment.Center),
                        color = color,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Controles táctiles (HU-02 y HU-10 T04): botones grandes, debajo del área de juego.
            if (state.status != GameStatus.MENU) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = gameManager::togglePause,
                        enabled = playing,
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .semantics { contentDescription = "Pausar partida" }
                    ) {
                        Text("II", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = gameManager::toggleAutoFire,
                        modifier = Modifier.heightIn(min = 56.dp)
                    ) {
                        Text(if (state.autoFire) "AUTO ✓" else "AUTO", color = Color.White, fontSize = 16.sp)
                    }
                    Button(
                        onClick = { gameManager.shoot() },
                        enabled = playing,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 120.dp)
                            .heightIn(min = 56.dp)
                    ) {
                        Text("DISPARAR", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Menú, pausa, Game Over y victoria (HU-04 y HU-10)
        GameOverlay(
            state = state,
            levelCount = gameManager.levelManager.levels.size,
            onStart = gameManager::startGame,
            onResume = gameManager::resume,
            onRestart = gameManager::restart,
            onMenu = gameManager::goToMenu,
            onToggleAutoFire = gameManager::toggleAutoFire,
            onBulletSpeedChange = gameManager::setBulletSpeed,
            records = records, // HU-12
            // HU-11 T06: activar y desactivar música y efectos
            extraSettings = {
                SettingRow("Música") {
                    Switch(
                        checked = soundManager.musicEnabled,
                        onCheckedChange = { enabled ->
                            soundManager.changeMusic(enabled)
                            scope.launch { repository.saveAudioSettings(enabled, soundManager.effectsEnabled) }
                        }
                    )
                }
                SettingRow("Efectos de sonido") {
                    Switch(
                        checked = soundManager.effectsEnabled,
                        onCheckedChange = { enabled ->
                            soundManager.changeEffects(enabled)
                            scope.launch { repository.saveAudioSettings(soundManager.musicEnabled, enabled) }
                        }
                    )
                }
            }
        )
    }
}
