package com.zombietrain.game.screen

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.viewport.Viewport
import com.zombietrain.game.entity.Player
import com.zombietrain.game.entity.Wagon
import com.zombietrain.game.entity.Zombie
import com.zombietrain.game.systems.InventorySystem
import com.zombietrain.game.systems.TraderSystem
import com.zombietrain.game.systems.WaveSystem
import kotlin.random.Random

/**
 * Основной экран игры - управляет логикой вагонов, зомби, игрока
 */
class GameScreen(val camera: OrthographicCamera, val viewport: Viewport) {
    private val wagonList = mutableListOf<Wagon>()
    private var currentWagonIndex = 0
    private val player: Player
    private val shapeRenderer = ShapeRenderer()
    private var trainSpeed = 2f
    private var trainPosition = 0f
    private val waveSystem = WaveSystem()
    private val inventorySystem = InventorySystem()
    private val traderSystem = TraderSystem()
    private var gameRunning = true
    private var currentWaveCount = 0
    private val maxWagons = Int.MAX_VALUE // Бесконечные вагоны
    private var lastCheckpointWagon = 0
    
    init {
        // Инициализация игрока
        player = Player(x = 480f, y = 270f)
        
        // Создание начальных вагонов
        generateWagons(10)
    }
    
    private fun generateWagons(count: Int) {
        for (i in 0 until count) {
            val wagon = Wagon(
                index = wagonList.size,
                x = wagonList.size * 960f,
                width = 960f,
                height = 540f,
                difficulty = calculateDifficulty(wagonList.size)
            )
            wagonList.add(wagon)
        }
    }
    
    private fun calculateDifficulty(wagonIndex: Int): Float {
        // Сложность растёт с каждым вагоном
        return 1f + (wagonIndex * 0.15f)
    }
    
    fun update(deltaTime: Float) {
        if (!gameRunning) return
        
        handleInput()
        updateTrainMovement(deltaTime)
        updateCurrentWagon(deltaTime)
        updatePlayer(deltaTime)
        checkWagonTransition()
        checkGameOver()
    }
    
    private fun handleInput() {
        // Управление персонажем
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            player.moveLeft()
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            player.moveRight()
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            player.moveUp()
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            player.moveDown()
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            player.attack(getCurrentWagon()?.zombies ?: emptyList())
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            getCurrentWagon()?.openNearestCrate(player)
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.T)) {
            // Открыть торговца
            traderSystem.openTrade(player, inventorySystem)
        }
    }
    
    private fun updateTrainMovement(deltaTime: Float) {
        // Поезд ускоряется со временем
        trainSpeed += deltaTime * 0.5f
        trainPosition += trainSpeed
        
        // Генерируем новые вагоны если нужно
        if (wagonList.size < currentWagonIndex + 15) {
            generateWagons(5)
        }
    }
    
    private fun updateCurrentWagon(deltaTime: Float) {
        val wagon = getCurrentWagon() ?: return
        
        // Обновляем волны зомби
        waveSystem.update(deltaTime, wagon, calculateDifficulty(currentWagonIndex))
        
        // Обновляем зомби
        for (zombie in wagon.zombies) {
            zombie.update(deltaTime, player, wagon)
        }
        
        // Проверяем столкновения с зомби
        for (zombie in wagon.zombies) {
            if (player.collidesWith(zombie)) {
                player.takeDamage(zombie.damage)
            }
        }
    }
    
    private fun updatePlayer(deltaTime: Float) {
        player.update(deltaTime)
    }
    
    private fun checkWagonTransition() {
        val wagon = getCurrentWagon() ?: return
        
        // Если игрок прошёл вагон
        if (player.x > wagon.x + wagon.width) {
            currentWagonIndex++
            lastCheckpointWagon = currentWagonIndex
            currentWaveCount++
            
            // Каждые 5 вагонов появляется торговец
            if (currentWaveCount % 5 == 0) {
                traderSystem.spawnTrader(wagonList[currentWagonIndex])
            }
        }
    }
    
    private fun checkGameOver() {
        if (player.health <= 0) {
            gameRunning = false
            // Возрождение в последнем пройденном вагоне
            respawnPlayer()
        }
    }
    
    private fun respawnPlayer() {
        val respawnWagon = wagonList[lastCheckpointWagon]
        player.x = respawnWagon.x + respawnWagon.width / 2
        player.y = respawnWagon.y + respawnWagon.height / 2
        player.health = player.maxHealth
        gameRunning = true
    }
    
    private fun getCurrentWagon(): Wagon? {
        return if (currentWagonIndex < wagonList.size) {
            wagonList[currentWagonIndex]
        } else null
    }
    
    fun render() {
        camera.update()
        shapeRenderer.projectionMatrix = camera.combined
        
        // Отрисовка вагонов с изометрической камерой
        for (i in currentWagonIndex - 1..currentWagonIndex + 1) {
            if (i >= 0 && i < wagonList.size) {
                renderWagon(wagonList[i])
            }
        }
        
        // Отрисовка игрока
        renderPlayer()
        
        // Отрисовка UI
        renderUI()
    }
    
    private fun renderWagon(wagon: Wagon) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        
        // Рисуем вагон с изометрическим видом (45 градусов)
        // Передняя часть не видна
        shapeRenderer.color = 0.3f, 0.3f, 0.35f, 1f
        shapeRenderer.rect(wagon.x, wagon.y, wagon.width, wagon.height)
        
        // Рисуем ящики
        for (crate in wagon.crates) {
            shapeRenderer.color = 0.6f, 0.4f, 0.2f, 1f
            shapeRenderer.rect(crate.x, crate.y, crate.width, crate.height)
        }
        
        // Рисуем зомби
        for (zombie in wagon.zombies) {
            shapeRenderer.color = if (zombie.isMutant) 0.8f else 0.4f
            shapeRenderer.color.g = 0f
            shapeRenderer.color.b = 0f
            shapeRenderer.circle(zombie.x, zombie.y, 15f)
        }
        
        // Рисуем торговца если есть
        if (wagon.hasTrader) {
            shapeRenderer.color = 1f, 1f, 0f, 1f
            shapeRenderer.rect(wagon.traderX, wagon.traderY, 30f, 30f)
        }
        
        shapeRenderer.end()
    }
    
    private fun renderPlayer() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = 0f, 1f, 0f, 1f
        shapeRenderer.circle(player.x, player.y, 12f)
        shapeRenderer.end()
    }
    
    private fun renderUI() {
        // Отображаем статистику
        Gdx.app.log("GAME", "Вагон: $currentWagonIndex | HP: ${player.health} | Волна: $currentWaveCount | Скорость поезда: $trainSpeed")
    }
    
    fun dispose() {
        shapeRenderer.dispose()
    }
}
