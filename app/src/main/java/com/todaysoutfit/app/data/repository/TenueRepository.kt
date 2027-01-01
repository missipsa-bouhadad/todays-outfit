package com.todaysoutfit.app.data.repository

import com.todaysoutfit.app.data.local.TenueComplete
import com.todaysoutfit.app.data.local.TenueDao
import com.todaysoutfit.app.data.local.TenueEnregistree
import com.todaysoutfit.app.data.local.TenueEnregistreeVetement
import kotlinx.coroutines.flow.Flow

class TenueRepository(private val dao: TenueDao) {
    val tenues: Flow<List<TenueComplete>> = dao.observerToutes()

    suspend fun ajouter(tenue: TenueEnregistree, vetements: List<TenueEnregistreeVetement>): Long =
        dao.ajouter(tenue, vetements)

    suspend fun renommer(id: Long, nom: String) = dao.renommer(id, nom)

    suspend fun remplacerVetements(id: Long, vetements: List<TenueEnregistreeVetement>) =
        dao.remplacerVetements(id, vetements)

    suspend fun supprimer(id: Long) = dao.supprimer(id)

    suspend fun trouver(id: Long): TenueComplete? = dao.trouver(id)
}
