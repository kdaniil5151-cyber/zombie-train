package com.zombietrain.game

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.viewport.FitViewport
import com.zombietrain.game.screen.GameScreen

/**
 * Главный класс игры - точка входа
 */
class ZombieTrainGame : ApplicationAdapter() {
    private lateinit var camera: OrthographicCamera
    private lateinit var viewport: FitViewport
    private lateinit var gameScreen: GameScreen
    
    override fun create() {
        // Инициализация камеры
        camera = OrthographicCamera(WORLD_WIDTH, WORLD_HEIGHT)
        viewport = FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera)
        
        // Инициализация основного экрана
        gameScreen = GameScreen(camera, viewport)
    }
    
    override fun render() {
        // Очистка экрана
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.12f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        
        // Обновление логики игры
        val deltaTime = Gdx.graphics.deltaTime
        gameScreen.update(deltaTime)
        
        // Отрисовка
        gameScreen.render()
    }
    
    override fun resize(width: Int, height: Int) {
        viewport.update(width, height)
    }
    
    override fun dispose() {
        gameScreen.dispose()
    }
    
    companion object {
        const val WORLD_WIDTH = 960f
        const val WORLD_HEIGHT = 540f
    }
}
