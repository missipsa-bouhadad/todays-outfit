package com.todaysoutfit.app

import android.content.Context
import androidx.room.Room
import com.todaysoutfit.app.data.local.AppDatabase
import com.todaysoutfit.app.data.local.LocalisationService
import com.todaysoutfit.app.data.local.RetraitFond
import com.todaysoutfit.app.data.local.StockagePhotos
import com.todaysoutfit.app.data.repository.LocalisationRepository
import com.todaysoutfit.app.data.repository.TenueRepository
import com.todaysoutfit.app.data.repository.VetementRepository

// Crée une seule fois les objets partagés par toute l'app
class AppContainer(context: Context) {
    private val database =
        Room.databaseBuilder(context, AppDatabase::class.java, "todays_outfit.db").build()

    val vetementRepository = VetementRepository(database.vetementDao())

    val tenueRepository = TenueRepository(database.tenueDao())

    val localisationRepository = LocalisationRepository(database.localisationDao())
    val localisationService = LocalisationService(context, localisationRepository)

    val stockagePhotos = StockagePhotos(context)

    // L'outil de Google est long à préparer, on le garde pour les retraits suivants
    val retraitFond = RetraitFond(context, stockagePhotos)
}
