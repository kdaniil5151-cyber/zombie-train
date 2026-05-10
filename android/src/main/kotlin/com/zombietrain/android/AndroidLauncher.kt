package com.zombietrain.android

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.zombietrain.game.ZombieTrainGame

/**
 * Android точка входа в приложение
 */
class AndroidLauncher : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val config = AndroidApplicationConfiguration()
        config.useCompass = false
        config.useAccelerometer = false
        
        initialize(ZombieTrainGame(), config)
    }
}
