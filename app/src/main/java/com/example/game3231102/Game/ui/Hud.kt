package com.example.game3231102.Game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.PowerUpType

/**
 * Barra de información de la partida (HU-10 T03): vidas, puntuación,
 * récord, nivel y mejoras activas. Va encima del área de juego con fondo
 * propio, así el texto siempre tiene buen contraste (T08).
 */
@Composable
fun Hud(
    state: GameState,
    levelGoal: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF101828), RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics {
                contentDescription = "Vidas ${state.lives}, puntos ${state.score.current}, nivel ${state.level}"
            },
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "♥".repeat(state.lives).ifEmpty { "–" },
                color = Color(0xFFFF5252),
                fontSize = 20.sp
            )
            Text(
                text = "NIVEL ${state.level}",
                color = Color.Cyan,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${state.score.current} pts",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Récord: ${state.score.best}", color = Color.LightGray, fontSize = 14.sp)
            Text(
                text = if (state.bossFight) "¡Jefe final!" else "Meta: $levelGoal pts",
                color = Color.LightGray,
                fontSize = 14.sp
            )
        }
        if (state.activeEffects.isNotEmpty()) {
            Text(
                text = "Mejoras: " + effectsText(state.activeEffects),
                color = Color.Yellow,
                fontSize = 14.sp
            )
        }
    }
}

/** Mejoras activas con su tiempo restante (HU-08 T07). */
fun effectsText(effects: Map<PowerUpType, Long>): String =
    effects.entries.joinToString("  ") { (type, ms) -> "${type.label} ${(ms + 999) / 1000}s" }
