package com.zombietrain.game.entity

import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Класс зомби с поддержкой мутантов
 */
class Zombie(
    var x: Float,
    var y: Float,
    val isMutant: Boolean = false
) {
    var health = if (isMutant) 50f else 30f
    var maxHealth = health
    var damage = if (isMutant) 20f else 10f
    var speed = if (isMutant) 150f else 100f
    var attackRange = 50f
    var attackCooldown = 0f
    var attackDelay = 1.5f
    
    val width = 30f
    val height = 30f
    
    private var targetX = x
    private var targetY = y
    private val random = Random(System.currentTimeMillis())
    
    fun update(deltaTime: Float, player: Player, wagon: Wagon) {
        // Обновляем cooldown атаки
        if (attackCooldown > 0) {
            attackCooldown -= deltaTime
        }
        
        val distanceToPlayer = distanceTo(player)
        
        // Если зомби видит игрока
        if (distanceToPlayer < 300f) {
            // Движемся к игроку
            moveTowards(player.x, player.y, deltaTime)
            
            // Если достаточно близко, атакуем
            if (distanceToPlayer < attackRange && attackCooldown <= 0) {
                player.takeDamage(damage)
                attackCooldown = attackDelay
            }
        } else {
            // Случайное движение
            if (random.nextFloat() < 0.02f) {
                targetX = wagon.x + random.nextFloat() * wagon.width
                targetY = wagon.y + random.nextFloat() * wagon.height
            }
            moveTowards(targetX, targetY, deltaTime)
        }
        
        // Ограничиваем движение границами вагона
        x = x.coerceIn(wagon.x, wagon.x + wagon.width - width)
        y = y.coerceIn(wagon.y, wagon.y + wagon.height - height)
    }
    
    private fun moveTowards(targetX: Float, targetY: Float, deltaTime: Float) {
        val dx = targetX - x
        val dy = targetY - y
        val distance = sqrt(dx * dx + dy * dy)
        
        if (distance > 5f) {
            val moveX = (dx / distance) * speed * deltaTime
            val moveY = (dy / distance) * speed * deltaTime
            x += moveX
            y += moveY
        }
    }
    
    fun takeDamage(dmg: Float) {
        health -= dmg
    }
    
    fun distanceTo(player: Player): Float {
        return sqrt((x - player.x) * (x - player.x) + (y - player.y) * (y - player.y))
    }
    
    fun isAlive(): Boolean {
        return health > 0
    }
}
