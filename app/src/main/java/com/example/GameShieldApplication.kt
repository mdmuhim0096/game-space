package com.example

import android.app.Application
import com.example.data.GameShieldController

class GameShieldApplication : Application() {

    lateinit var controller: GameShieldController
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        controller = GameShieldController(this)
    }

    companion object {
        @Volatile
        private var instance: GameShieldApplication? = null

        fun getController(context: android.content.Context): GameShieldController {
            val app = context.applicationContext as? GameShieldApplication ?: instance
            return app!!.controller
        }
    }
}
