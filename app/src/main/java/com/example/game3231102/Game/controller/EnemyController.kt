package com.example.game3231102.Game.controller

import com.example.game3231102.Game.model.Enemy

class EnemyController {
    fun moveEnemy(enemy: Enemy, speed: Float): Enemy{
        return enemy.copy(y = enemy.y + speed)
    }
}