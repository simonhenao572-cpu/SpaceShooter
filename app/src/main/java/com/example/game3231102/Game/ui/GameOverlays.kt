package com.example.game3231102.Game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.utils.GameConstants

/**
 * Pantallas superpuestas según el estado de la partida (HU-04):
 * menú, pausa, Game Over y victoria. Solo muestran información y
 * avisan qué botón se tocó; no cambian el estado por su cuenta.
 */
@Composable
fun GameOverlay(
    state: GameState,
    onStart: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state.status) {
        GameStatus.PLAYING -> Unit
        GameStatus.MENU -> OverlayPanel(
            title = "SPACE SHOOTER",
            titleColor = Color.Cyan,
            message = "Destruye ${GameConstants.ENEMIES_TO_WIN} enemigos para ganar.\nTienes ${GameConstants.INITIAL_LIVES} vidas.",
            primaryText = "JUGAR",
            onPrimary = onStart,
            modifier = modifier
        )
        GameStatus.PAUSED -> OverlayPanel(
            title = "PAUSA",
            titleColor = Color.White,
            message = "Vidas: ${state.lives}   ·   Destruidos: ${state.enemiesDestroyed}",
            primaryText = "CONTINUAR",
            onPrimary = onResume,
            secondaryText = "REINICIAR",
            onSecondary = onRestart,
            tertiaryText = "MENÚ",
            onTertiary = onMenu,
            modifier = modifier
        )
        GameStatus.GAME_OVER -> OverlayPanel(
            title = "GAME OVER",
            titleColor = Color.Red,
            message = "Enemigos destruidos: ${state.enemiesDestroyed}",
            primaryText = "NUEVA PARTIDA",
            onPrimary = onRestart,
            secondaryText = "MENÚ",
            onSecondary = onMenu,
            modifier = modifier
        )
        GameStatus.VICTORY -> OverlayPanel(
            title = "¡VICTORIA!",
            titleColor = Color.Green,
            message = "Destruiste ${state.enemiesDestroyed} enemigos\ncon ${state.lives} vida(s) restante(s).",
            primaryText = "JUGAR DE NUEVO",
            onPrimary = onRestart,
            secondaryText = "MENÚ",
            onSecondary = onMenu,
            modifier = modifier
        )
    }
}

@Composable
private fun OverlayPanel(
    title: String,
    titleColor: Color,
    message: String,
    primaryText: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryText: String? = null,
    onSecondary: () -> Unit = {},
    tertiaryText: String? = null,
    onTertiary: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            Button(onClick = onPrimary, modifier = Modifier.widthIn(min = 200.dp)) {
                Text(primaryText)
            }
            if (secondaryText != null) {
                OutlinedButton(onClick = onSecondary, modifier = Modifier.widthIn(min = 200.dp)) {
                    Text(secondaryText, color = Color.White)
                }
            }
            if (tertiaryText != null) {
                OutlinedButton(onClick = onTertiary, modifier = Modifier.widthIn(min = 200.dp)) {
                    Text(tertiaryText, color = Color.White)
                }
            }
        }
    }
}
