package com.example.game3231102.Game.model

/**
 * Enemigo (HU-06 T01). (x, y) es la esquina superior izquierda de su rectángulo.
 *
 * @param health vida actual; cuando llega a 0 el enemigo se destruye.
 * @param vx velocidad horizontal actual (positiva = derecha), usada por los
 *           movimientos horizontal y diagonal.
 */
data class Enemy(
    override val x: Float = 0f,
    override val y: Float = 0f,
    val type: EnemyType = EnemyType.BASIC,
    override val width: Float = type.width,
    override val height: Float = type.height,
    val health: Int = type.maxHealth,
    val speed: Float = type.speed,
    val vx: Float = type.horizontalSpeed,
    val damage: Int = type.damage,
    /** Puntos que da al ser destruido (HU-05 T02). */
    val points: Int = type.points
) : Collidable {
    val maxHealth: Int get() = type.maxHealth
    val isDestroyed: Boolean get() = health <= 0
}
