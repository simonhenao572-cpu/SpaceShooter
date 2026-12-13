package com.example.game3231102.Game.model

import com.example.game3231102.Game.utils.GameConstants

/**
 * Toda la información de una partida en un solo objeto inmutable.
 * Cada cambio crea una copia nueva (copy), y así Compose detecta
 * el cambio y vuelve a dibujar la pantalla.
 */
data class GameState(
    val canvasWidth: Float = 0f,
    val canvasHeight: Float = 0f,
    val player: Player? = null,
    val enemies: List<Enemy> = emptyList(),
    val bullets: List<Bullet> = emptyList(),
    val explosions: List<Explosion> = emptyList(),
    val enemiesDestroyed: Int = 0,
    val playerHits: Int = 0,
    val bulletSpeed: Float = GameConstants.BULLET_SPEED,
    val autoFire: Boolean = false,
    val score: Int = 0,
    val lives: Int = GameConstants.INITIAL_LIVES,
    val status: GameStatus = GameStatus.PLAYING
) {
    /** El área de juego ya tiene tamaño cuando el Canvas se midió. */
    val isReady: Boolean get() = canvasWidth > 0f && canvasHeight > 0f
}
