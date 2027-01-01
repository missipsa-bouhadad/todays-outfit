package com.todaysoutfit.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TenueDao {
    @Insert
    suspend fun ajouterTenue(tenue: TenueEnregistree): Long

    @Insert
    suspend fun ajouterVetements(vetements: List<TenueEnregistreeVetement>)

    // Transaction : tout est enregistré, ou rien. Pas de tenue sans ses vêtements en cas de problème
    @Transaction
    suspend fun ajouter(tenue: TenueEnregistree, vetements: List<TenueEnregistreeVetement>): Long {
        val id = ajouterTenue(tenue)
        // L'id de la tenue n'est connu que maintenant
        ajouterVetements(vetements.map { it.copy(tenueId = id) })
        return id
    }

    @Query("UPDATE tenue_enregistree SET nom = :nom WHERE id = :id")
    suspend fun renommer(id: Long, nom: String)

    // Transaction : Room lit plusieurs tables, qui ne doivent pas changer entre-temps
    @Transaction
    @Query("SELECT * FROM tenue_enregistree WHERE supprime = 0 ORDER BY id DESC")
    fun observerToutes(): Flow<List<TenueComplete>>
}
