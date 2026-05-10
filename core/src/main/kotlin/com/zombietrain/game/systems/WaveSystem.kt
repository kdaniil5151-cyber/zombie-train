package com.zombietrain.game.systems

import com.zombietrain.game.entity.Wagon
import com.zombietrain.game.entity.Zombie
import kotlin.random.Random

/**
 * Система волн атак зомби
 */
class WaveSystem {
    private var timeSinceWave = 0f
    private var nextWaveTime = 20f
    private val random = Random()
    
    fun update(deltaTime: Float, wagon: Wagon, difficulty: Float) {
        timeSinceWave += deltaTime
        
        // Каждые 20 секунд новая волна
        if (timeSinceWave >= nextWaveTime) {
            spawnWave(wagon, difficulty)
            timeSinceWave = 0f
            nextWaveTime = (15f - difficulty).coerceAtLeast(8f) // Волны чаще с возрастанием сложности
        }
        
        // Обновляем зомби в вагоне
        wagon.updateZombies(deltaTime, null!!) // Передаём игрока из GameScreen
    }
    
    private fun spawnWave(wagon: Wagon, difficulty: Float) {
        val waveSize = (3 + (difficulty * 2).toInt()).coerceAtMost(12)
        val mutantCount = (difficulty.toInt() / 3).coerceAtLeast(0)
        
        // Спауним зомби
        for (i in 0 until waveSize) {
            val zombie = Zombie(
                x = wagon.x + random.nextFloat() * wagon.width,
                y = wagon.y + random.nextFloat() * wagon.height,
                isMutant = i < mutantCount
            )
            wagon.zombies.add(zombie)
        }
    }
}
