package com.todaysoutfit.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VetementDao {
    // Renvoie l'id du nouveau vêtement
    // suspend : attend la fin de l'enregistrement sans bloquer l'écran
    @Insert
    suspend fun ajouter(vetement: Vetement): Long

    // Remplace le vêtement qui a le même id
    @Update
    suspend fun modifier(vetement: Vetement)

    // Le vêtement reste dans la base, pour garder l'historique
    @Query("UPDATE vetement SET supprime = 1 WHERE id = :id")
    suspend fun supprimer(id: Long)

    // Renvoie null si aucun vêtement n'a cet id
    @Query("SELECT * FROM vetement WHERE id = :id")
    suspend fun trouver(id: Long): Vetement?

    // Renvoie tous les vêtements non supprimés (ordonés)
    // Flow : la liste se met à jour toute seule quand la table change
    @Query("SELECT * FROM vetement WHERE supprime = 0 ORDER BY id DESC")
    fun observerTous(): Flow<List<Vetement>>
}
