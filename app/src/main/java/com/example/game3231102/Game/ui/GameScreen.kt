package com.example.game3231102.Game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.model.PowerUpType
import com.example.game3231102.Game.utils.GameConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Pantalla del juego. Solo conecta la interfaz con GameManager:
 * no genera, mueve ni filtra objetos por su cuenta.
 */
@Composable
fun GameScreen(
    modifier: Modifier = Modifier
) {
    val gameManager = remember { GameManager() }
    val state = gameManager.state

    // Bucle del juego: cada frame le pide a GameManager que avance.
    LaunchedEffect(gameManager) {
        while (isActive) {
            delay(GameConstants.FRAME_DELAY_MS)
            gameManager.update(GameConstants.FRAME_DELAY_MS)
        }
    }

    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // Área de juego: ocupa todo el espacio menos la barra de controles.
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            GameCanvas(
                state = state,
                onCanvasSizeChanged = gameManager::onCanvasSizeChanged,
                onPlayerDrag = gameManager::onPlayerDrag,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = "Space Shooter",
                modifier = Modifier.align(Alignment.TopCenter),
                color = Color.White
            )
            // Vidas y contadores (HU-03 y HU-04)
            Text(
                text = "Vidas: ${"♥".repeat(state.lives)}\n" +
                    "Puntos: ${state.score.current}   Récord: ${state.score.best}\n" +
                    "Nivel ${state.level}: ${state.score.current}/" +
                    "${gameManager.levelManager.levelConfig(state.level).scoreToComplete} pts" +
                    activeEffectsText(state.activeEffects),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 24.dp),
                color = Color.White
            )
            // Botón de pausa (HU-04 T06)
            if (state.status == GameStatus.PLAYING) {
                OutlinedButton(
                    onClick = gameManager::pause,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    Text("II", color = Color.White)
                }
            }
            // Menú, pausa, Game Over y victoria (HU-04 T08 y T09)
            // Aviso de aparición del jefe (HU-09 T09)
            if (state.status == GameStatus.PLAYING && state.bossWarningMs > 0L) {
                Text(
                    text = "¡JEFE FINAL!",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Red,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Vida del jefe en texto (HU-09 T03)
            state.boss?.let { boss ->
                Text(
                    text = "JEFE  ${boss.health}/${boss.maxHealth}  ·  Fase ${boss.phase}",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 56.dp, end = 8.dp),
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }
            // Aviso de nivel (HU-07 T06)
            if (state.status == GameStatus.PLAYING && state.levelBannerMs > 0L && state.bossWarningMs == 0L) {
                Text(
                    text = "NIVEL ${state.level}",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Cyan,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            GameOverlay(
                state = state,
                levelCount = gameManager.levelManager.levels.size,
                onStart = gameManager::startGame,
                onResume = gameManager::resume,
                onRestart = gameManager::restart,
                onMenu = gameManager::goToMenu
            )
        }

        // Controles de disparo (HU-02 T04 y T05), debajo del área de juego
        // para que los botones nunca tapen la nave.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = gameManager::toggleAutoFire) {
                Text(if (state.autoFire) "AUTO: ON" else "AUTO: OFF")
            }
            // Velocidad de los proyectiles (HU-02 T07)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { gameManager.setBulletSpeed(state.bulletSpeed - 5f) }) {
                    Text("-", color = Color.White)
                }
                Text(text = "Vel ${state.bulletSpeed.toInt()}", color = Color.White)
                TextButton(onClick = { gameManager.setBulletSpeed(state.bulletSpeed + 5f) }) {
                    Text("+", color = Color.White)
                }
            }
            Button(onClick = { gameManager.shoot() }) {
                Text("DISPARAR")
            }
        }
    }
}

/** Mejoras activas con su tiempo restante, para el HUD (HU-08 T07). */
private fun activeEffectsText(effects: Map<PowerUpType, Long>): String {
    if (effects.isEmpty()) return ""
    return "\nMejoras: " + effects.entries.joinToString("  ") { (type, ms) ->
        "${type.label} ${(ms + 999) / 1000}s"
    }
}
