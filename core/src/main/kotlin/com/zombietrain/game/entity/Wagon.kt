package com.zombietrain.game.entity

import kotlin.random.Random

/**
 * Класс вагона поезда - уровня игры
 */
class Wagon(
    val index: Int,
    val x: Float,
    val width: Float,
    val height: Float,
    val difficulty: Float
) {
    val zombies = mutableListOf<Zombie>()
    val crates = mutableListOf<Crate>()
    var hasTrader = false
    var traderX = x + width / 2
    var traderY = y + height / 2
    
    val y = 0f
    private val random = Random(index.toLong())
    
    init {
        generateCrates()
        generateZombies()
    }
    
    private fun generateCrates() {
        val crateCount = (3 + difficulty.toInt()).coerceAtMost(8)
        for (i in 0 until crateCount) {
            val crate = Crate(
                x = x + random.nextFloat() * (width - 40f),
                y = y + random.nextFloat() * (height - 40f),
                width = 40f,
                height = 40f
            )
            crates.add(crate)
        }
    }
    
    private fun generateZombies() {
        val zombieCount = (2 + (difficulty * 2).toInt()).coerceAtMost(15)
        val mutantCount = (difficulty.toInt() / 2).coerceAtLeast(0)
        
        // Обычные зомби
        for (i in 0 until (zombieCount - mutantCount)) {
            val zombie = Zombie(
                x = x + random.nextFloat() * width,
                y = y + random.nextFloat() * height,
                isMutant = false
            )
            zombies.add(zombie)
        }
        
        // Мутанты
        for (i in 0 until mutantCount) {
            val mutant = Zombie(
                x = x + random.nextFloat() * width,
                y = y + random.nextFloat() * height,
                isMutant = true
            )
            zombies.add(mutant)
        }
    }
    
    fun openNearestCrate(player: Player) {
        var nearestCrate: Crate? = null
        var minDistance = Float.MAX_VALUE
        
        for (crate in crates) {
            val distance = kotlin.math.sqrt(
                (player.x - crate.x) * (player.x - crate.x) +
                (player.y - crate.y) * (player.y - crate.y)
            )
            if (distance < 100f && distance < minDistance) {
                nearestCrate = crate
                minDistance = distance
            }
        }
        
        if (nearestCrate != null) {
            nearestCrate.open(player)
            crates.remove(nearestCrate)
        }
    }
    
    fun updateZombies(deltaTime: Float, player: Player) {
        for (zombie in zombies) {
            zombie.update(deltaTime, player, this)
        }
        
        // Удаляем мёртвых зомби
        zombies.removeAll { !it.isAlive() }
    }
}

/**
 * Класс ящика/контейнера
 */
class Crate(val x: Float, val y: Float, val width: Float, val height: Float) {
    fun open(player: Player) {
        // Выдаём случайное оружие или предмет
        val random = Random(System.currentTimeMillis())
        val weaponType = listOf("pistol", "shotgun", "rifle", "grenade", "medkit").random()
        
        when (weaponType) {
            "pistol" -> player.weapons.add(Weapon("Пистолет", 15f, 100, 0.5f))
            "shotgun" -> player.weapons.add(Weapon("Дробовик", 30f, 20, 1.5f))
            "rifle" -> player.weapons.add(Weapon("Винтовка", 25f, 60, 0.8f))
            "grenade" -> player.weapons.add(Weapon("Граната", 50f, 10, 2f))
            "medkit" -> player.heal(50f)
        }
    }
}

import com.zombietrain.game.systems.Weapon
