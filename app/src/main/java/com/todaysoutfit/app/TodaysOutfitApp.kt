package com.todaysoutfit.app

import android.app.Application

// Créée par Android au lancement de l'app, avant MainActivity
class TodaysOutfitApp : Application() {
    // private set : container est lisible partout, mais modifiable seulement dans cette classe
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
