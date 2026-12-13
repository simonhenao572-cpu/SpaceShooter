package com.example.game3231102.Game.model

/**
 * Patrones de movimiento de los enemigos (HU-06 T03 a T06).
 */
enum class MovementPattern {
    /** Baja en línea recta (comportamiento original). */
    VERTICAL,

    /** Se desplaza de izquierda a derecha y rebota en los bordes, bajando despacio. */
    HORIZONTAL,

    /** Baja en diagonal y rebota en los bordes laterales. */
    DIAGONAL,

    /** Baja y ajusta su posición horizontal hacia la nave. */
    CHASER
}

/**
 * Tipos de enemigo con sus características (HU-06 T02).
 * Cada tipo define tamaño, vida, velocidad, daño, puntos, movimiento y color (ARGB).
 */
enum class EnemyType(
    val displayName: String,
    val width: Float,
    val height: Float,
    val maxHealth: Int,
    val speed: Float,
    val horizontalSpeed: Float,
    val damage: Int,
    val points: Int,
    val movement: MovementPattern,
    val color: Long
) {
    BASIC("Básico", 50f, 40f, maxHealth = 1, speed = 5f, horizontalSpeed = 0f, damage = 1, points = 10, movement = MovementPattern.VERTICAL, color = 0xFFF44336),
    FAST("Rápido", 40f, 32f, maxHealth = 1, speed = 9f, horizontalSpeed = 4f, damage = 1, points = 20, movement = MovementPattern.DIAGONAL, color = 0xFFFFEB3B),
    TANK("Resistente", 66f, 52f, maxHealth = 3, speed = 3f, horizontalSpeed = 0f, damage = 1, points = 50, movement = MovementPattern.VERTICAL, color = 0xFF9C27B0),
    ZIGZAG("Zigzag", 48f, 38f, maxHealth = 1, speed = 2.5f, horizontalSpeed = 6f, damage = 1, points = 25, movement = MovementPattern.HORIZONTAL, color = 0xFF4CAF50),
    CHASER("Perseguidor", 44f, 44f, maxHealth = 2, speed = 4f, horizontalSpeed = 3f, damage = 1, points = 40, movement = MovementPattern.CHASER, color = 0xFFFF9800)
}
