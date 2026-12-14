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
    /** Mejoras que están cayendo (HU-08). */
    val powerUps: List<PowerUp> = emptyList(),
    /** Efectos activos y milisegundos que les quedan (HU-08). */
    val activeEffects: Map<PowerUpType, Long> = emptyMap(),
    val enemiesDestroyed: Int = 0,
    val playerHits: Int = 0,
    val bulletSpeed: Float = GameConstants.BULLET_SPEED,
    val autoFire: Boolean = false,
    val score: Score = Score(),
    val lives: Int = GameConstants.INITIAL_LIVES,
    val invulnerableMs: Long = 0L,
    val level: Int = 1,
    /** Tiempo restante del aviso "NIVEL X" en pantalla (HU-07 T06). */
    val levelBannerMs: Long = 0L,
    /** Jefe final en pantalla (HU-09) y sus proyectiles. */
    val boss: Boss? = null,
    val enemyBullets: List<EnemyBullet> = emptyList(),
    /** true desde que aparece el jefe hasta que termina la partida. */
    val bossFight: Boolean = false,
    /** Tiempo restante del aviso "¡JEFE FINAL!". */
    val bossWarningMs: Long = 0L,
    val bossDefeated: Boolean = false,
    /** Fondo de estrellas (HU-11 T01). */
    val stars: List<Star> = emptyList(),
    /** Destello en la punta de la nave al disparar (HU-11 T02). */
    val muzzleFlashMs: Long = 0L,
    /** Tiempo jugado en la partida actual, sin pausas (HU-12). */
    val playTimeMs: Long = 0L,
    val status: GameStatus = GameStatus.MENU
) {
    /** La nave está protegida justo después de recibir daño (HU-04 T04). */
    val isInvulnerable: Boolean get() = invulnerableMs > 0L

    fun hasEffect(type: PowerUpType): Boolean = activeEffects.containsKey(type)

    /** El área de juego ya tiene tamaño cuando el Canvas se midió. */
    val isReady: Boolean get() = canvasWidth > 0f && canvasHeight > 0f
}
