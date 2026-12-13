package com.example.game3231102.Game.manager

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.PlayerController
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
    private val enemyController: EnemyController = EnemyController()
) {
    /** Estado observable: cuando cambia, Compose redibuja la pantalla. */
    var state by mutableStateOf(GameState())
        private set

    private var timeSinceLastSpawnMs = 0L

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
     * Avanza la partida un paso: mueve enemigos, quita los que salieron
     * y genera uno nuevo cuando corresponde.
     */
    fun update(elapsedMs: Long) {
        val current = state
        if (!current.isReady) return

        var enemies = current.enemies
            .map { enemyController.moveEnemy(it, GameConstants.ENEMY_SPEED) }
            .filterNot { enemyController.isOutOfScreen(it, current.canvasHeight) }

        timeSinceLastSpawnMs += elapsedMs
        if (timeSinceLastSpawnMs >= GameConstants.ENEMY_SPAWN_INTERVAL_MS) {
            timeSinceLastSpawnMs = 0L
            enemies = enemies + enemyController.createEnemy(current.canvasWidth)
        }

        state = current.copy(enemies = enemies)
    }
}
