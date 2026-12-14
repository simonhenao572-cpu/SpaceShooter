package com.example.game3231102.Game.model

/**
 * Jefe final (HU-09 T01).
 *
 * @param health vida actual; @param maxHealth vida máxima.
 * @param vx velocidad horizontal actual (rebota en los bordes).
 * @param entering true mientras baja a su posición al aparecer (T09).
 * @param attackTimerMs tiempo acumulado desde el último ataque.
 */
data class Boss(
    override val x: Float,
    override val y: Float,
    override val width: Float = WIDTH,
    override val height: Float = HEIGHT,
    val maxHealth: Int = MAX_HEALTH,
    val health: Int = MAX_HEALTH,
    val vx: Float = 2f,
    val entering: Boolean = true,
    val attackTimerMs: Long = 0L
) : Collidable {

    /** Fase según la vida restante (T05): 1 (> 66 %), 2 (33-66 %), 3 (< 33 %). */
    val phase: Int
        get() = when {
            health * 3 > maxHealth * 2 -> 1
            health * 3 > maxHealth -> 2
            else -> 3
        }

    val healthRatio: Float get() = health.toFloat() / maxHealth
    val isDefeated: Boolean get() = health <= 0

    /** Punto débil (T06): el núcleo en el centro inferior del jefe. */
    val weakPoint: Collidable
        get() = Area(
            x = x + width * 0.4f,
            y = y + height * 0.55f,
            width = width * 0.2f,
            height = height * 0.45f
        )

    /** Rectángulo simple para el punto débil. */
    data class Area(
        override val x: Float,
        override val y: Float,
        override val width: Float,
        override val height: Float
    ) : Collidable

    companion object {
        const val WIDTH = 220f
        const val HEIGHT = 100f
        const val MAX_HEALTH = 60
        const val TARGET_Y = 70f
    }
}

/**
 * Proyectil disparado por el jefe hacia el jugador (HU-09 T04).
 * (vx, vy) es la velocidad en píxeles por frame.
 */
data class EnemyBullet(
    override val x: Float,
    override val y: Float,
    val vx: Float,
    val vy: Float,
    override val width: Float = 12f,
    override val height: Float = 12f
) : Collidable
