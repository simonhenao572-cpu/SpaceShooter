package com.example.game3231102.Game

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.game3231102.Game.data.RecordRepository
import com.example.game3231102.Game.ui.GameScreen
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de interfaz de la HU-10 (se ejecutan en el emulador).
 * Recorren el menú, las pantallas de navegación, el HUD y la pausa.
 */
@RunWith(AndroidJUnit4::class)
class HU10InterfazTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun setUp() {
        // Desde la HU-12 los récords se guardan en el teléfono: se borran para empezar limpio
        runBlocking {
            RecordRepository(InstrumentationRegistry.getInstrumentation().targetContext).clearRecords()
        }
        rule.setContent { GameScreen() }
        // El bucle del juego nunca termina: el reloj se avanza a mano.
        rule.mainClock.autoAdvance = false
        avanzar()
    }

    private fun avanzar(ms: Long = 300L) {
        rule.mainClock.advanceTimeBy(ms)
        rule.waitForIdle()
    }

    private fun tocar(texto: String) {
        rule.onNodeWithText(texto).performScrollTo().performClick()
        avanzar()
    }

    @Test
    fun elMenuPrincipalMuestraNombreYBotones() {
        rule.onNodeWithText("SPACE").assertIsDisplayed()
        rule.onNodeWithText("JUGAR").assertIsDisplayed()
        rule.onNodeWithText("INSTRUCCIONES").assertIsDisplayed()
        rule.onNodeWithText("CONFIGURACIÓN").assertIsDisplayed()
        rule.onNodeWithText("RÉCORDS").assertIsDisplayed()
    }

    @Test
    fun seNavegaAInstruccionesYSeVuelve() {
        tocar("INSTRUCCIONES")
        rule.onNodeWithText("MEJORAS").performScrollTo().assertIsDisplayed()
        tocar("VOLVER")
        rule.onNodeWithText("JUGAR").assertIsDisplayed()
    }

    @Test
    fun laConfiguracionMuestraLasOpciones() {
        tocar("CONFIGURACIÓN")
        rule.onNodeWithText("Disparo automático").assertIsDisplayed()
        rule.onNodeWithText("Velocidad de disparo: 15").assertIsDisplayed()
        tocar("+")
        rule.onNodeWithText("Velocidad de disparo: 20").assertIsDisplayed()
    }

    @Test
    fun losRecordsSinPartidasMuestranAviso() {
        tocar("RÉCORDS")
        rule.onNodeWithText("Todavía no hay partidas registradas.").assertIsDisplayed()
    }

    @Test
    fun alJugarSeVenElHudYLosControles() {
        tocar("JUGAR")
        // "NIVEL 1" aparece en el HUD y en el aviso grande
        rule.onAllNodesWithText("NIVEL 1")[0].assertIsDisplayed()
        rule.onNodeWithText("DISPARAR").assertIsDisplayed()
        rule.onNodeWithText("0 pts").assertIsDisplayed()
    }

    @Test
    fun laPausaMuestraElMenuSuperpuesto() {
        tocar("JUGAR")
        rule.onNodeWithContentDescription("Pausar partida").performClick()
        avanzar()
        rule.onNodeWithText("PAUSA").assertIsDisplayed()
        rule.onNodeWithText("CONTINUAR").assertIsDisplayed()
        tocar("CONTINUAR")
        rule.onNodeWithText("DISPARAR").assertIsDisplayed()
    }
}
