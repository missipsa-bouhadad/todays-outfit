package com.todaysoutfit.app.data.repository

import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.local.VetementDao
import kotlinx.coroutines.flow.Flow

class VetementRepository(private val dao: VetementDao) {
    val vetements: Flow<List<Vetement>> = dao.observerTous()

    suspend fun ajouter(vetement: Vetement): Long = dao.ajouter(vetement)

    suspend fun modifier(vetement: Vetement) = dao.modifier(vetement)

    suspend fun supprimer(id: Long) = dao.supprimer(id)

    suspend fun trouver(id: Long): Vetement? = dao.trouver(id)
}
