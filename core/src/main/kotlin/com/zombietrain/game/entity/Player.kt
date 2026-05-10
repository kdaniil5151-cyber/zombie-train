package com.zombietrain.game.entity

import com.zombietrain.game.systems.Weapon
import kotlin.math.abs

/**
 * Класс персонажа игрока
 */
class Player(var x: Float, var y: Float) {
    var health = 100f
    var maxHealth = 100f
    var armor = 10f
    var level = 1
    var experience = 0f
    var speed = 200f
    var damage = 10f
    
    // Оружие
    var currentWeapon: Weapon? = null
    var weapons = mutableListOf<Weapon>()
    
    // Размер
    val width = 24f
    val height = 24f
    
    fun moveLeft() {
        x -= speed * 0.016f
    }
    
    fun moveRight() {
        x += speed * 0.016f
    }
    
    fun moveUp() {
        y += speed * 0.016f
    }
    
    fun moveDown() {
        y -= speed * 0.016f
    }
    
    fun attack(zombies: List<Zombie>) {
        if (currentWeapon == null) {
            // Атака кулаками
            for (zombie in zombies) {
                if (distanceTo(zombie) < 50f) {
                    zombie.takeDamage(damage)
                }
            }
        } else {
            // Атака оружием
            currentWeapon?.use(this, zombies)
        }
    }
    
    fun takeDamage(dmg: Float) {
        val actualDamage = dmg - (armor * 0.1f)
        health -= actualDamage.coerceAtLeast(0f)
    }
    
    fun heal(amount: Float) {
        health = (health + amount).coerceAtMost(maxHealth)
    }
    
    fun addExperience(exp: Float) {
        experience += exp
        if (experience >= level * 100f) {
            levelUp()
        }
    }
    
    private fun levelUp() {
        level++
        maxHealth += 10f
        health = maxHealth
        armor += 2f
        damage += 5f
        experience = 0f
    }
    
    fun distanceTo(other: Player): Float {
        return kotlin.math.sqrt((x - other.x) * (x - other.x) + (y - other.y) * (y - other.y))
    }
    
    fun distanceTo(zombie: Zombie): Float {
        return kotlin.math.sqrt((x - zombie.x) * (x - zombie.x) + (y - zombie.y) * (y - zombie.y))
    }
    
    fun collidesWith(zombie: Zombie): Boolean {
        val distance = distanceTo(zombie)
        return distance < width / 2 + 15f
    }
    
    fun update(deltaTime: Float) {
        // Обновления состояния игрока
    }
}
