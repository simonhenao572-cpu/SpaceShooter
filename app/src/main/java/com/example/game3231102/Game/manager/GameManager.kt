package com.example.game3231102.Game.manager

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.game3231102.Game.controller.BulletController
import com.example.game3231102.Game.controller.CollisionController
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.PlayerController
import com.example.game3231102.Game.controller.ScoreController
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Explosion
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.utils.GameConstants

/**
 * Coordina la lógica general de la partida.
 *
 * GameScreen solo le avisa lo que pasa (cambió el tamaño de la pantalla,
 * el jugador arrastró el dedo, tocó un botón, pasó un frame) y GameManager
 * decide qué hacer usando los controladores. El resultado queda en [state].
 */
class GameManager(
    private val playerController: PlayerController = PlayerController(),
    private val enemyController: EnemyController = EnemyController(),
    private val bulletController: BulletController = BulletController(),
    private val collisionController: CollisionController = CollisionController(),
    private val scoreController: ScoreController = ScoreController(),
    val levelManager: LevelManager = LevelManager()
) {
    /** Estado observable: cuando cambia, Compose redibuja la pantalla. */
    var state by mutableStateOf(GameState())
        private set

    private var timeSinceLastSpawnMs = 0L

    // Arranca "cargado" para que el primer disparo salga de inmediato.
    private var timeSinceLastShotMs = GameConstants.FIRE_COOLDOWN_MS
    private var timeSinceLastAutoShotMs = 0L

    // ---------------------------------------------------------------------
    // Pantalla y controles
    // ---------------------------------------------------------------------

    /** Se llama cuando el Canvas se mide o cambia de tamaño. */
    fun onCanvasSizeChanged(width: Float, height: Float) {
        val current = state
        val player = current.player
        val positionedPlayer = if (player == null) {
            initialPlayer(width, height)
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
        if (current.status != GameStatus.PLAYING) return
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
     * Devuelve false si no se está jugando o si no pasó el tiempo mínimo entre disparos.
     */
    fun shoot(): Boolean {
        val current = state
        if (current.status != GameStatus.PLAYING || !current.isReady) return false
        val player = current.player ?: return false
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

    // ---------------------------------------------------------------------
    // Estados de la partida (HU-04)
    // ---------------------------------------------------------------------

    /** Empieza una partida nueva desde el menú, Game Over o Victoria. */
    fun startGame() {
        resetGame()
        state = state.copy(
            status = GameStatus.PLAYING,
            levelBannerMs = GameConstants.LEVEL_BANNER_MS
        )
    }

    /** Detiene temporalmente la partida (T06). */
    fun pause() {
        if (state.status == GameStatus.PLAYING) {
            state = state.copy(status = GameStatus.PAUSED)
        }
    }

    /** Continúa la partida pausada. */
    fun resume() {
        if (state.status == GameStatus.PAUSED) {
            state = state.copy(status = GameStatus.PLAYING)
        }
    }

    fun togglePause() {
        if (state.status == GameStatus.PAUSED) resume() else pause()
    }

    /** Reinicia posición, enemigos, proyectiles, vidas y puntuación (T07). */
    fun restart() = startGame()

    /** Vuelve a la pantalla de inicio. */
    fun goToMenu() {
        resetGame()
        state = state.copy(status = GameStatus.MENU)
    }

    // ---------------------------------------------------------------------
    // Bucle del juego
    // ---------------------------------------------------------------------

    /**
     * Avanza la partida un paso: mueve enemigos y proyectiles, detecta
     * colisiones, descuenta vidas y decide si la partida terminó.
     * Si la partida no está en PLAYING no hace nada (así funciona la pausa).
     */
    fun update(elapsedMs: Long) {
        if (!state.isReady || state.status != GameStatus.PLAYING) return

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

        // HU-06: cada enemigo se mueve según su patrón (vertical, horizontal, diagonal, perseguidor)
        val movedEnemies = current.enemies
            .map { enemyController.move(it, current.canvasWidth, current.player) }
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

        // HU-04: vidas e invulnerabilidad.
        // Aunque varios enemigos toquen la nave en el mismo frame se pierde UNA vida,
        // y durante la invulnerabilidad no se pierden más.
        var invulnerableMs = (current.invulnerableMs - elapsedMs).coerceAtLeast(0L)
        var lives = current.lives
        val validHit = enemiesOnPlayer.isNotEmpty() && invulnerableMs == 0L
        if (validHit) {
            lives -= 1
            invulnerableMs = GameConstants.INVULNERABILITY_MS
        }

        // Explosiones: envejecen, se quitan las terminadas y se agregan las nuevas.
        val explosions = current.explosions
            .map { it.copy(ageMs = it.ageMs + elapsedMs) }
            .filterNot { it.isFinished } +
            (hits.destroyedEnemies + enemiesOnPlayer).map { explosionAt(it) }

        // HU-07: la frecuencia y el tipo de enemigos dependen del nivel
        val levelConfig = levelManager.levelConfig(current.level)
        timeSinceLastSpawnMs += elapsedMs
        if (timeSinceLastSpawnMs >= levelConfig.spawnIntervalMs) {
            timeSinceLastSpawnMs = 0L
            enemies = enemies + enemyController.createEnemy(current.canvasWidth, levelConfig)
        }

        val enemiesDestroyed = current.enemiesDestroyed + hits.destroyedEnemies.size

        // HU-05: puntos por enemigo destruido
        var score = scoreController.addPointsFor(current.score, hits.destroyedEnemies)

        // HU-07: avance de nivel
        var level = current.level
        var levelBannerMs = (current.levelBannerMs - elapsedMs).coerceAtLeast(0L)
        var levelsCompleted = false
        if (lives > 0 && levelManager.isLevelCompleted(level, score.current)) {
            if (levelManager.isLastLevel(level)) {
                levelsCompleted = true
            } else {
                level += 1
                levelBannerMs = GameConstants.LEVEL_BANNER_MS
            }
        }

        // HU-04 T05 y T09: derrota y victoria (ganar = superar el último nivel)
        val status = when {
            lives <= 0 -> GameStatus.GAME_OVER
            levelsCompleted -> GameStatus.VICTORY
            else -> GameStatus.PLAYING
        }

        // HU-05: registro del resultado al terminar
        if (status != GameStatus.PLAYING) {
            score = scoreController.registerFinalScore(score)
        }

        state = current.copy(
            enemies = enemies,
            bullets = hits.remainingBullets,
            explosions = explosions,
            enemiesDestroyed = enemiesDestroyed,
            playerHits = current.playerHits + if (validHit) 1 else 0,
            lives = lives.coerceAtLeast(0),
            invulnerableMs = invulnerableMs,
            score = score,
            level = level,
            levelBannerMs = levelBannerMs,
            status = status
        )
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    /** Deja la partida como nueva, conservando el tamaño de pantalla y la configuración. */
    private fun resetGame() {
        val current = state
        timeSinceLastSpawnMs = 0L
        timeSinceLastShotMs = GameConstants.FIRE_COOLDOWN_MS
        timeSinceLastAutoShotMs = 0L
        state = GameState(
            canvasWidth = current.canvasWidth,
            canvasHeight = current.canvasHeight,
            player = if (current.isReady) initialPlayer(current.canvasWidth, current.canvasHeight) else null,
            bulletSpeed = current.bulletSpeed,
            autoFire = current.autoFire,
            // El marcador vuelve a 0, pero el récord y la clasificación se conservan.
            score = scoreController.resetForNewGame(current.score),
            status = current.status
        )
    }

    /** Nave centrada en la parte inferior. */
    private fun initialPlayer(width: Float, height: Float): Player {
        val player = Player()
        return playerController.moveTo(
            player = player,
            x = (width - player.width) / 2f,
            y = height - player.height - GameConstants.PLAYER_BOTTOM_MARGIN,
            canvasWidth = width,
            canvasHeight = height
        )
    }

    private fun explosionAt(enemy: Enemy): Explosion = Explosion(
        centerX = enemy.x + enemy.width / 2f,
        centerY = enemy.y + enemy.height / 2f
    )
}
