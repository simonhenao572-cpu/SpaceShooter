package com.example.game3231102.Game

import com.example.game3231102.Game.manager.GameManager
import com.example.game3231102.Game.ui.effectsText
import com.example.game3231102.Game.model.PowerUpType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de la HU-10 sobre la adaptación a distintos tamaños de pantalla.
 * (Las pruebas de la interfaz están en androidTest/HU10InterfazTest.)
 */
class HU10PantallasTest {

    @Test
    fun alGirarLaPantallaLaNaveConservaSuPosicionRelativa() {
        val manager = GameManager()
        manager.onCanvasSizeChanged(1080f, 1920f) // vertical
        manager.startGame()
        val antes = manager.state.player!!
        val relX = (antes.x + antes.width / 2f) / 1080f

        manager.onCanvasSizeChanged(2200f, 900f) // horizontal
        val despues = manager.state.player!!
        assertEquals(relX, (despues.x + despues.width / 2f) / 2200f, 0.05f)
        assertTrue(despues.y + despues.height <= 900f)

        manager.onCanvasSizeChanged(1080f, 1920f) // de vuelta a vertical
        val final = manager.state.player!!
        assertEquals(antes.x, final.x, 15f)
        assertEquals(antes.y, final.y, 30f)
    }

    @Test
    fun laNaveSiempreQuedaDentroEnCualquierResolucion() {
        val manager = GameManager()
        manager.onCanvasSizeChanged(1080f, 1920f)
        manager.startGame()
        val tamanos = listOf(480f to 800f, 720f to 1280f, 1440f to 3120f, 2560f to 1600f, 320f to 480f)
        for ((w, h) in tamanos) {
            manager.onCanvasSizeChanged(w, h)
            val p = manager.state.player!!
            assertTrue("x en $w×$h", p.x >= 0f && p.x + p.width <= w)
            assertTrue("y en $w×$h", p.y >= 0f && p.y + p.height <= h)
        }
    }

    @Test
    fun elTextoDeMejorasRedondeaLosSegundosHaciaArriba() {
        val texto = effectsText(mapOf(PowerUpType.DOUBLE_SHOT to 4_200L, PowerUpType.SHIELD to 900L))
        assertEquals("x2 5s  ESC 1s", texto)
    }
}
