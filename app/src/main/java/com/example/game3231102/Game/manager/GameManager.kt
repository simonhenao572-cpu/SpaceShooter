package com.example.game3231102.Game.manager

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.game3231102.Game.controller.BossController
import com.example.game3231102.Game.controller.BulletController
import com.example.game3231102.Game.controller.CollisionController
import com.example.game3231102.Game.controller.EnemyController
import com.example.game3231102.Game.controller.PlayerController
import com.example.game3231102.Game.controller.PowerUpController
import com.example.game3231102.Game.controller.StarfieldController
import com.example.game3231102.Game.controller.ScoreController
import com.example.game3231102.Game.model.Enemy
import com.example.game3231102.Game.model.Explosion
import com.example.game3231102.Game.model.GameEvent
import com.example.game3231102.Game.model.GameRecord
import com.example.game3231102.Game.model.GameState
import com.example.game3231102.Game.model.GameStatus
import com.example.game3231102.Game.model.Player
import com.example.game3231102.Game.model.PowerUpType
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
    val levelManager: LevelManager = LevelManager(),
    private val powerUpController: PowerUpController = PowerUpController(),
    /** HU-09: si es null no hay jefe y se gana al superar el último nivel. */
    private val bossController: BossController? = BossController(),
    private val starfieldController: StarfieldController = StarfieldController(),
    /** Reloj para la fecha de cada partida (se puede reemplazar en pruebas). */
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    /** Estado observable: cuando cambia, Compose redibuja la pantalla. */
    var state by mutableStateOf(GameState())
        private set

    private var timeSinceLastSpawnMs = 0L

    /** HU-11: eventos del último frame para reproducir sonidos. */
    private val pendingEvents = mutableListOf<GameEvent>()

    /** HU-12: resultado de la última partida terminada, pendiente de guardar. */
    private var finishedRecord: GameRecord? = null

    /** Entrega (una sola vez) la partida que acaba de terminar, para guardarla. */
    fun drainFinishedRecord(): GameRecord? {
        val record = finishedRecord
        finishedRecord = null
        return record
    }

    /**
     * HU-12: carga el historial guardado para que el récord y la clasificación
     * se conserven entre sesiones (criterio pendiente de la HU-05).
     */
    fun loadHistory(records: List<GameRecord>) {
        val scores = records.map { it.score }.sortedDescending()
        state = state.copy(
            score = state.score.copy(
                best = maxOf(state.score.best, scores.firstOrNull() ?: 0),
                ranking = scores.take(GameConstants.RANKING_SIZE)
            )
        )
    }

    /** Entrega los eventos ocurridos desde la última llamada y los borra. */
    fun drainEvents(): List<GameEvent> {
        val events = pendingEvents.toList()
        pendingEvents.clear()
        return events
    }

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
        } else if (current.isReady) {
            // HU-10 T07: si la pantalla cambia (por ejemplo al girar), la nave conserva
            // su posición RELATIVA (mismo % del ancho y del alto) y sigue dentro.
            playerController.moveTo(
                player = player,
                x = player.x / current.canvasWidth * width,
                y = player.y / current.canvasHeight * height,
                canvasWidth = width,
                canvasHeight = height
            )
        } else {
            playerController.moveTo(player, player.x, player.y, width, height)
        }
        state = current.copy(
            canvasWidth = width,
            canvasHeight = height,
            player = positionedPlayer,
            // HU-11: estrellas del fondo para el nuevo tamaño
            stars = starfieldController.create(width, height)
        )
    }

    /**
     * HU-11 T01: mueve el fondo de estrellas. Se llama siempre (también en el menú),
     * excepto en pausa, para que la pantalla se sienta viva.
     */
    fun updateBackground() {
        val current = state
        if (!current.isReady || current.status == GameStatus.PAUSED) return
        state = current.copy(
            stars = starfieldController.move(current.stars, current.canvasWidth, current.canvasHeight)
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
        if (timeSinceLastShotMs < fireCooldownMs(current)) return false

        timeSinceLastShotMs = 0L
        // HU-08: con disparo doble salen dos proyectiles
        val shot = bulletController.createShot(
            player = player,
            speed = current.bulletSpeed,
            doubleShot = current.hasEffect(PowerUpType.DOUBLE_SHOT)
        )
        state = current.copy(
            bullets = current.bullets + shot,
            muzzleFlashMs = GameConstants.MUZZLE_FLASH_MS // HU-11 T02
        )
        pendingEvents += GameEvent.SHOT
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
        // Si nadie consume los eventos (por ejemplo en pruebas), no se acumulan sin límite
        if (pendingEvents.size > MAX_PENDING_EVENTS) pendingEvents.clear()

        timeSinceLastShotMs += elapsedMs
        if (state.autoFire) {
            timeSinceLastAutoShotMs += elapsedMs
            if (timeSinceLastAutoShotMs >= autoFireIntervalMs(state) && shoot()) {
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

        // HU-11: impacto que no destruyó (resistentes) y explosiones
        val bulletsUsedOnEnemies = movedBullets.size - hits.remainingBullets.size
        if (bulletsUsedOnEnemies > hits.destroyedEnemies.size) pendingEvents += GameEvent.ENEMY_HIT
        if (hits.destroyedEnemies.isNotEmpty()) pendingEvents += GameEvent.EXPLOSION

        // HU-03: impactos enemigo-jugador
        val player = current.player
        val enemiesOnPlayer = if (player != null) {
            collisionController.enemiesHittingPlayer(hits.remainingEnemies, player)
        } else {
            emptyList()
        }
        var enemies = hits.remainingEnemies - enemiesOnPlayer.toSet()

        // HU-09: jefe final. Recibe los proyectiles que no tocaron enemigos.
        var bullets = hits.remainingBullets
        var boss = current.boss
        var enemyBullets = if (bossController != null) {
            current.enemyBullets
                .map { bossController.moveBullet(it) }
                .filterNot { bossController.isOutOfScreen(it, current.canvasWidth, current.canvasHeight) }
        } else {
            emptyList()
        }
        var bossDefeated = false
        var defeatedBoss: com.example.game3231102.Game.model.Boss? = null
        if (boss != null && bossController != null) {
            val bossHits = bossController.applyHits(boss, bullets)
            bullets = bossHits.remainingBullets
            boss = bossHits.boss
            if (bossHits.hits > 0) pendingEvents += GameEvent.ENEMY_HIT
            if (boss.isDefeated) {
                bossDefeated = true       // T07
                pendingEvents += GameEvent.BOSS_DEFEATED
                defeatedBoss = boss
                boss = null
                enemyBullets = emptyList()
            } else {
                val bossUpdate = bossController.update(boss, current.canvasWidth, player, elapsedMs)
                boss = bossUpdate.boss
                enemyBullets = enemyBullets + bossUpdate.newBullets
            }
        }
        // Proyectiles del jefe o el cuerpo del jefe que tocan la nave
        val enemyBulletsOnPlayer = if (player != null) {
            enemyBullets.filter { collisionController.intersects(it, player) }
        } else {
            emptyList()
        }
        enemyBullets = enemyBullets - enemyBulletsOnPlayer.toSet()
        val bossTouchesPlayer = boss != null && player != null && collisionController.intersects(boss, player)

        // HU-04: vidas e invulnerabilidad.
        // Aunque varios enemigos toquen la nave en el mismo frame se pierde UNA vida,
        // y durante la invulnerabilidad no se pierden más.
        var invulnerableMs = (current.invulnerableMs - elapsedMs).coerceAtLeast(0L)
        var lives = current.lives
        // HU-08: los efectos activos pierden tiempo; con escudo no se pierden vidas
        var effects = powerUpController.tick(current.activeEffects, elapsedMs)
        val hasShield = effects.containsKey(PowerUpType.SHIELD)
        val touched = enemiesOnPlayer.isNotEmpty() || enemyBulletsOnPlayer.isNotEmpty() || bossTouchesPlayer
        val validHit = touched && invulnerableMs == 0L && !hasShield
        if (validHit) {
            lives -= 1
            invulnerableMs = GameConstants.INVULNERABILITY_MS
            pendingEvents += GameEvent.PLAYER_HIT
        }

        // HU-08: las mejoras caen; algunos enemigos destruidos sueltan una nueva
        val fallingPowerUps = current.powerUps
            .map { powerUpController.move(it) }
            .filterNot { powerUpController.isOutOfScreen(it, current.canvasHeight) } +
            hits.destroyedEnemies.mapNotNull { powerUpController.maybeDrop(it, current.canvasWidth) }
        // La nave recoge las que toca (T05) y se aplica su efecto (T06)
        val collected = if (player != null) {
            fallingPowerUps.filter { collisionController.intersects(it, player) }
        } else {
            emptyList()
        }
        val powerUps = fallingPowerUps - collected.toSet()
        if (collected.isNotEmpty()) pendingEvents += GameEvent.POWER_UP
        for (powerUp in collected) {
            if (powerUp.type == PowerUpType.EXTRA_LIFE) {
                lives = (lives + 1).coerceAtMost(GameConstants.MAX_LIVES)
            } else {
                effects = powerUpController.activate(effects, powerUp.type)
            }
        }

        // Explosiones: envejecen, se quitan las terminadas y se agregan las nuevas.
        val explosions = current.explosions
            .map { it.copy(ageMs = it.ageMs + elapsedMs) }
            .filterNot { it.isFinished } +
            (hits.destroyedEnemies + enemiesOnPlayer).map { explosionAt(it) } +
            (defeatedBoss?.let { bossExplosions(it) } ?: emptyList())

        // HU-07: la frecuencia y el tipo de enemigos dependen del nivel
        val levelConfig = levelManager.levelConfig(current.level)
        timeSinceLastSpawnMs += elapsedMs
        // Durante la pelea con el jefe no aparecen enemigos normales
        val bossFightActive = current.bossFight
        if (!bossFightActive && timeSinceLastSpawnMs >= levelConfig.spawnIntervalMs) {
            timeSinceLastSpawnMs = 0L
            enemies = enemies + enemyController.createEnemy(current.canvasWidth, levelConfig)
        }

        val enemiesDestroyed = current.enemiesDestroyed + hits.destroyedEnemies.size

        // HU-05: puntos por enemigo destruido
        var score = scoreController.addPointsFor(current.score, hits.destroyedEnemies)
        // HU-09 T08: recompensa por derrotar al jefe
        if (bossDefeated) score = scoreController.addBonus(score, BossController.REWARD_POINTS)

        // HU-07: avance de nivel
        var level = current.level
        var levelBannerMs = (current.levelBannerMs - elapsedMs).coerceAtLeast(0L)
        var levelsCompleted = false
        var bossFight = current.bossFight
        var bossWarningMs = (current.bossWarningMs - elapsedMs).coerceAtLeast(0L)
        if (lives > 0 && !bossFight && levelManager.isLevelCompleted(level, score.current)) {
            if (levelManager.isLastLevel(level)) {
                if (bossController == null) {
                    levelsCompleted = true
                } else {
                    // HU-09 T09: al superar el último nivel aparece el jefe con un aviso
                    bossFight = true
                    boss = bossController.spawn(current.canvasWidth)
                    bossWarningMs = GameConstants.BOSS_WARNING_MS
                    pendingEvents += GameEvent.BOSS_APPEARS
                }
            } else {
                level += 1
                levelBannerMs = GameConstants.LEVEL_BANNER_MS
                pendingEvents += GameEvent.LEVEL_UP
            }
        }

        // HU-04 T05 y T09: derrota y victoria (ganar = superar el último nivel)
        val status = when {
            lives <= 0 -> GameStatus.GAME_OVER
            levelsCompleted || bossDefeated -> GameStatus.VICTORY
            else -> GameStatus.PLAYING
        }

        if (status == GameStatus.GAME_OVER) pendingEvents += GameEvent.GAME_OVER
        if (status == GameStatus.VICTORY) pendingEvents += GameEvent.VICTORY

        // HU-05: registro del resultado al terminar
        val playTimeMs = current.playTimeMs + elapsedMs
        if (status != GameStatus.PLAYING) {
            score = scoreController.registerFinalScore(score)
            // HU-12 T04: datos de la partida para guardar en el teléfono
            finishedRecord = GameRecord(
                dateMillis = clock(),
                score = score.current,
                level = level,
                enemiesDestroyed = enemiesDestroyed,
                durationMs = playTimeMs,
                victory = status == GameStatus.VICTORY
            )
        }

        state = current.copy(
            enemies = enemies,
            bullets = bullets,
            explosions = explosions,
            boss = boss,
            enemyBullets = enemyBullets,
            bossFight = bossFight,
            bossWarningMs = bossWarningMs,
            bossDefeated = current.bossDefeated || bossDefeated,
            powerUps = powerUps,
            activeEffects = effects,
            enemiesDestroyed = enemiesDestroyed,
            playerHits = current.playerHits + if (validHit) 1 else 0,
            lives = lives.coerceAtLeast(0),
            invulnerableMs = invulnerableMs,
            score = score,
            level = level,
            levelBannerMs = levelBannerMs,
            muzzleFlashMs = (state.muzzleFlashMs - elapsedMs).coerceAtLeast(0L),
            playTimeMs = playTimeMs,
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
            stars = current.stars,
            // El marcador vuelve a 0, pero el récord y la clasificación se conservan.
            score = scoreController.resetForNewGame(current.score),
            status = current.status
        )
    }

    /** HU-08: con disparo rápido el tiempo entre disparos se reduce a la mitad. */
    private fun fireCooldownMs(s: GameState): Long =
        if (s.hasEffect(PowerUpType.RAPID_FIRE)) GameConstants.FIRE_COOLDOWN_MS / 2 else GameConstants.FIRE_COOLDOWN_MS

    private fun autoFireIntervalMs(s: GameState): Long =
        if (s.hasEffect(PowerUpType.RAPID_FIRE)) GameConstants.AUTO_FIRE_INTERVAL_MS / 2 else GameConstants.AUTO_FIRE_INTERVAL_MS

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

    /** Varias explosiones repartidas sobre el jefe derrotado. */
    private fun bossExplosions(boss: com.example.game3231102.Game.model.Boss): List<Explosion> =
        listOf(0.2f, 0.5f, 0.8f).flatMap { fx ->
            listOf(0.3f, 0.7f).map { fy ->
                Explosion(boss.x + boss.width * fx, boss.y + boss.height * fy, durationMs = 900L)
            }
        }

    private fun explosionAt(enemy: Enemy): Explosion = Explosion(
        centerX = enemy.x + enemy.width / 2f,
        centerY = enemy.y + enemy.height / 2f
    )

    companion object {
        private const val MAX_PENDING_EVENTS = 200
    }
}
