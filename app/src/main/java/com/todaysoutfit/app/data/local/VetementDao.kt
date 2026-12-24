package com.todaysoutfit.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VetementDao {
    // Renvoie l'id du nouveau vêtement
    // suspend : attend la fin de l'enregistrement sans bloquer l'écran
    @Insert
    suspend fun ajouter(vetement: Vetement): Long

    // Renvoie tous les vêtements non supprimés (ordonés)
    // Flow : la liste se met à jour toute seule quand la table change
    @Query("SELECT * FROM vetement WHERE supprime = 0 ORDER BY id DESC")
    fun observerTous(): Flow<List<Vetement>>
}
