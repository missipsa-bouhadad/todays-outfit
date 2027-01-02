package com.todaysoutfit.app.data.repository

import com.todaysoutfit.app.data.local.Localisation
import com.todaysoutfit.app.data.local.LocalisationDao
import kotlinx.coroutines.flow.Flow

class LocalisationRepository(private val dao: LocalisationDao) {
    val localisation: Flow<Localisation?> = dao.observer()

    suspend fun enregistrer(localisation: Localisation) = dao.enregistrer(localisation)
}
