package com.example.game3231102.Game.utils

/**
 * Valores de configuración del juego reunidos en un solo lugar.
 * Antes estaban repetidos como "números mágicos" en GameScreen,
 * GameCanvas y PlayerController.
 */
object GameConstants {
    // Bucle del juego
    const val FRAME_DELAY_MS = 30L

    // Nave del jugador
    const val PLAYER_WIDTH = 60f
    const val PLAYER_HEIGHT = 50f
    const val PLAYER_BOTTOM_MARGIN = 40f
    const val DRAG_SENSITIVITY = 2.8f

    // Enemigos (tamaño, velocidad y puntos de cada tipo están en EnemyType, HU-06)
    const val ENEMY_SPEED = 5f
    const val ENEMY_SPAWN_INTERVAL_MS = 1500L
    const val ENEMY_POINTS = 10

    // Proyectiles (HU-02)
    const val BULLET_WIDTH = 8f
    const val BULLET_HEIGHT = 20f
    const val BULLET_SPEED = 15f
    const val BULLET_MIN_SPEED = 5f
    const val BULLET_MAX_SPEED = 40f
    const val FIRE_COOLDOWN_MS = 250L
    const val AUTO_FIRE_INTERVAL_MS = 400L

    // Colisiones y explosiones (HU-03)
    const val EXPLOSION_DURATION_MS = 400L
    const val EXPLOSION_MAX_RADIUS = 40f

    // Partida (HU-04)
    const val INITIAL_LIVES = 3
    const val MAX_LIVES = 5
    const val INVULNERABILITY_MS = 1500L
    const val INVULNERABILITY_BLINK_MS = 100L

    // Niveles (HU-07): la configuración de cada nivel está en LevelManager
    const val LEVEL_BANNER_MS = 2000L

    // Jefe final (HU-09)
    const val BOSS_WARNING_MS = 2500L

    // Efectos (HU-11)
    const val MUZZLE_FLASH_MS = 80L

    // Puntuación (HU-05)
    const val RANKING_SIZE = 5
}
