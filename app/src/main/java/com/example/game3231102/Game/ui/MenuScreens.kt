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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3231102.Game.data.StatsCalculator
import com.example.game3231102.Game.model.EnemyType
import com.example.game3231102.Game.model.GameRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.PowerUpType
import com.example.game3231102.Game.utils.GameConstants

/** Páginas del menú principal (HU-10 T02). */
enum class MenuPage { MAIN, INSTRUCTIONS, SETTINGS, RECORDS }

/**
 * Menú principal con navegación a instrucciones, configuración y récords (HU-10 T01 y T02).
 * La página actual se guarda con rememberSaveable para no perderla al girar la pantalla.
 */
@Composable
fun MainMenu(
    state: GameState,
    levelCount: Int,
    onPlay: () -> Unit,
    onToggleAutoFire: () -> Unit,
    onBulletSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    records: List<GameRecord> = emptyList(),
    extraSettings: @Composable () -> Unit = {}
) {
    var page by rememberSaveable { mutableStateOf(MenuPage.MAIN) }

    ScreenPanel(modifier) {
        when (page) {
            MenuPage.MAIN -> {
                Text("SPACE", color = Color.Cyan, fontSize = 44.sp, fontWeight = FontWeight.Black)
                Text("SHOOTER", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                Text(
                    "Supera $levelCount niveles y derrota al jefe final",
                    color = Color.LightGray,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                MenuButton("JUGAR", primary = true, onClick = onPlay)
                MenuButton("INSTRUCCIONES") { page = MenuPage.INSTRUCTIONS }
                MenuButton("CONFIGURACIÓN") { page = MenuPage.SETTINGS }
                MenuButton("RÉCORDS") { page = MenuPage.RECORDS }
            }

            MenuPage.INSTRUCTIONS -> {
                Title("INSTRUCCIONES")
                Paragraph(
                    "• Arrastra el dedo sobre la pantalla para mover la nave.\n" +
                        "• Toca DISPARAR o activa AUTO para disparar solo.\n" +
                        "• Tienes ${GameConstants.INITIAL_LIVES} vidas. Tras un golpe la nave parpadea y es invulnerable un momento.\n" +
                        "• Alcanza la meta de puntos para subir de nivel.\n" +
                        "• Tras el nivel $levelCount aparece el jefe final: dispárale al núcleo amarillo (daño ×3)."
                )
                Title("ENEMIGOS", size = 20)
                Paragraph(EnemyType.values().joinToString("\n") { "• ${it.displayName}: ${it.points} pts, vida ${it.maxHealth}" })
                Title("MEJORAS", size = 20)
                Paragraph(
                    "• x2: disparo doble\n• ESC: escudo\n• RÁP: disparo rápido\n• +1: vida extra" +
                        "\n(Duración: ${PowerUpType.DOUBLE_SHOT.durationMs / 1000} s aprox.)"
                )
                MenuButton("VOLVER") { page = MenuPage.MAIN }
            }

            MenuPage.SETTINGS -> {
                Title("CONFIGURACIÓN")
                SettingRow("Disparo automático") {
                    Switch(checked = state.autoFire, onCheckedChange = { onToggleAutoFire() })
                }
                SettingRow("Velocidad de disparo: ${state.bulletSpeed.toInt()}") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onBulletSpeedChange(state.bulletSpeed - 5f) }) { Text("−", color = Color.White) }
                        OutlinedButton(onClick = { onBulletSpeedChange(state.bulletSpeed + 5f) }) { Text("+", color = Color.White) }
                    }
                }
                extraSettings()
                MenuButton("VOLVER") { page = MenuPage.MAIN }
            }

            MenuPage.RECORDS -> {
                Title("RÉCORDS")
                if (records.isEmpty() && state.score.ranking.isEmpty()) {
                    Paragraph("Todavía no hay partidas registradas.")
                } else {
                    RecordsContent(records)
                }
                MenuButton("VOLVER") { page = MenuPage.MAIN }
            }
        }
    }
}

/** Estadísticas, clasificación e historial guardados en el teléfono (HU-12 T05-T07). */
@Composable
private fun RecordsContent(records: List<GameRecord>) {
    val stats = StatsCalculator.stats(records)
    Title("ESTADÍSTICAS", size = 20)
    StatLine("Partidas jugadas", "${stats.gamesPlayed}")
    StatLine("Mejor puntuación", "${stats.bestScore}")
    StatLine("Nivel máximo", "${stats.maxLevel}")
    StatLine("Victorias", "${stats.victories}")
    StatLine("Enemigos eliminados", "${stats.totalEnemies}")
    StatLine("Tiempo jugado", formatDuration(stats.totalPlayTimeMs))

    Title("CLASIFICACIÓN", size = 20)
    StatsCalculator.ranking(records, size = 5).forEachIndexed { i, r ->
        Text(
            text = "${i + 1}.  ${r.score} pts  ·  Nivel ${r.level}  ·  ${formatDate(r.dateMillis)}",
            color = if (i == 0) Color.Yellow else Color.White,
            fontSize = 16.sp
        )
    }

    Title("ÚLTIMAS PARTIDAS", size = 20)
    StatsCalculator.history(records, size = 5).forEach { r ->
        Text(
            text = "${formatDate(r.dateMillis)}  ·  ${r.score} pts  ·  ${formatDuration(r.durationMs)}" +
                if (r.victory) "  ·  ¡Victoria!" else "",
            color = Color.LightGray,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White, fontSize = 16.sp)
        Text(value, color = Color.Cyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(millis))

/** 75 000 ms → "1:15" */
fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

/** Fondo oscuro con contenido centrado y desplazable: se adapta a pantallas pequeñas y horizontales (T07). */
@Composable
fun ScreenPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) { content() }
    }
}

/** Botón grande y fácil de tocar: mínimo 56 dp de alto (T08). */
@Composable
fun MenuButton(text: String, primary: Boolean = false, onClick: () -> Unit) {
    val mod = Modifier.widthIn(min = 240.dp).heightIn(min = 56.dp)
    if (primary) {
        Button(onClick = onClick, modifier = mod) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    } else {
        OutlinedButton(onClick = onClick, modifier = mod) { Text(text, fontSize = 18.sp, color = Color.White) }
    }
}

@Composable
private fun Title(text: String, size: Int = 30) =
    Text(text, color = Color.Cyan, fontSize = size.sp, fontWeight = FontWeight.Bold)

@Composable
private fun Paragraph(text: String) =
    Text(text, color = Color.White, fontSize = 16.sp, modifier = Modifier.fillMaxWidth())

@Composable
fun SettingRow(label: String, control: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 18.sp)
        control()
    }
}
