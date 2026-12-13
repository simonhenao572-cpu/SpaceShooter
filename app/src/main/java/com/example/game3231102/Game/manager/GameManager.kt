package com.example.game3231102.Game.manager

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.game3231102.Game.controller.BulletController
import com.example.game3231102.Game.controller.CollisionController
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.PlayerController
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Explosion
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.utils.GameConstants

/**
 * Coordina la lógica general de la partida.
 *
 * GameScreen solo le avisa lo que pasa (cambió el tamaño de la pantalla,
 * el jugador arrastró el dedo, pasó un frame) y GameManager decide qué
 * hacer usando los controladores. El resultado queda en [state].
 */
class GameManager(
    private val playerController: PlayerController = PlayerController(),
    private val enemyController: EnemyController = EnemyController(),
    private val bulletController: BulletController = BulletController(),
    private val collisionController: CollisionController = CollisionController()
) {
    /** Estado observable: cuando cambia, Compose redibuja la pantalla. */
    var state by mutableStateOf(GameState())
        private set

    private var timeSinceLastSpawnMs = 0L

    // Arranca "cargado" para que el primer disparo salga de inmediato.
    private var timeSinceLastShotMs = GameConstants.FIRE_COOLDOWN_MS
    private var timeSinceLastAutoShotMs = 0L

    /** Se llama cuando el Canvas se mide o cambia de tamaño. */
    fun onCanvasSizeChanged(width: Float, height: Float) {
        val current = state
        val player = current.player ?: Player()
        val positionedPlayer = if (current.player == null) {
            // Primera vez: la nave aparece centrada abajo.
            playerController.moveTo(
                player = player,
                x = (width - player.width) / 2f,
                y = height - player.height - GameConstants.PLAYER_BOTTOM_MARGIN,
                canvasWidth = width,
                canvasHeight = height
            )
        } else {
            // Si la pantalla cambia (por ejemplo al girar), la nave sigue dentro.
            playerController.moveTo(player, player.x, player.y, width, height)
        }
        state = current.copy(
            canvasWidth = width,
            canvasHeight = height,
            player = positionedPlayer
        )
    }

    /** Se llama cuando el jugador arrastra el dedo. */
    fun onPlayerDrag(dragX: Float, dragY: Float) {
        val current = state
        val player = current.player ?: return
        state = current.copy(
            player = playerController.moveBy(
                player = player,
                dragX = dragX,
                dragY = dragY,
                sensitivity = GameConstants.DRAG_SENSITIVITY,
                canvasWidth = current.canvasWidth,
                canvasHeight = current.canvasHeight
            )
        )
    }

    /**
     * Dispara un proyectil desde la nave (botón táctil).
     * Devuelve false si todavía no pasó el tiempo mínimo entre disparos.
     */
    fun shoot(): Boolean {
        val current = state
        val player = current.player ?: return false
        if (!current.isReady) return false
        if (timeSinceLastShotMs < GameConstants.FIRE_COOLDOWN_MS) return false

        timeSinceLastShotMs = 0L
        state = current.copy(
            bullets = current.bullets + bulletController.createBullet(player, current.bulletSpeed)
        )
        return true
    }

    /** Activa o desactiva el disparo automático. */
    fun toggleAutoFire() {
        timeSinceLastAutoShotMs = 0L
        state = state.copy(autoFire = !state.autoFire)
    }

    /** Cambia la velocidad de los proyectiles nuevos (dentro de un rango válido). */
    fun setBulletSpeed(speed: Float) {
        state = state.copy(
            bulletSpeed = speed.coerceIn(GameConstants.BULLET_MIN_SPEED, GameConstants.BULLET_MAX_SPEED)
        )
    }

    /**
     * Avanza la partida un paso: mueve enemigos y proyectiles, quita los que
     * salieron, genera enemigos y dispara solo si está activo el modo automático.
     */
    fun update(elapsedMs: Long) {
        if (!state.isReady) return

        timeSinceLastShotMs += elapsedMs
        if (state.autoFire) {
            timeSinceLastAutoShotMs += elapsedMs
            if (timeSinceLastAutoShotMs >= GameConstants.AUTO_FIRE_INTERVAL_MS && shoot()) {
                timeSinceLastAutoShotMs = 0L
            }
        }

        val current = state
        val movedBullets = current.bullets
            .map { bulletController.moveBullet(it) }
            .filterNot { bulletController.isOutOfScreen(it) }

        val movedEnemies = current.enemies
            .map { enemyController.moveEnemy(it, GameConstants.ENEMY_SPEED) }
            .filterNot { enemyController.isOutOfScreen(it, current.canvasHeight) }

        // HU-03: impactos proyectil-enemigo
        val hits = collisionController.checkBulletEnemyCollisions(movedBullets, movedEnemies)

        // HU-03: impactos enemigo-jugador
        val player = current.player
        val enemiesOnPlayer = if (player != null) {
            collisionController.enemiesHittingPlayer(hits.remainingEnemies, player)
        } else {
            emptyList()
        }
        var enemies = hits.remainingEnemies - enemiesOnPlayer.toSet()

        // Explosiones: envejecen, se quitan las terminadas y se agregan las nuevas.
        val explosions = current.explosions
            .map { it.copy(ageMs = it.ageMs + elapsedMs) }
            .filterNot { it.isFinished } +
            (hits.destroyedEnemies + enemiesOnPlayer).map { explosionAt(it) }

        timeSinceLastSpawnMs += elapsedMs
        if (timeSinceLastSpawnMs >= GameConstants.ENEMY_SPAWN_INTERVAL_MS) {
            timeSinceLastSpawnMs = 0L
            enemies = enemies + enemyController.createEnemy(current.canvasWidth)
        }

        state = current.copy(
            enemies = enemies,
            bullets = hits.remainingBullets,
            explosions = explosions,
            enemiesDestroyed = current.enemiesDestroyed + hits.destroyedEnemies.size,
            playerHits = current.playerHits + enemiesOnPlayer.size
        )
    }

    private fun explosionAt(enemy: Enemy): Explosion = Explosion(
        centerX = enemy.x + enemy.width / 2f,
        centerY = enemy.y + enemy.height / 2f
    )
}
