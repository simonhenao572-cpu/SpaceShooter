package com.example.game3231102.Game.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.utils.GameConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Pantalla del juego. Solo conecta la interfaz con GameManager:
 * ya no genera, mueve ni filtra enemigos por su cuenta.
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

    Box(modifier = modifier.fillMaxSize()) {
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
    }
}
