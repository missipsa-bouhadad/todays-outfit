package com.todaysoutfit.app.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalisationDao {
    @Upsert
    suspend fun enregistrer(localisation: Localisation)

    @Query("SELECT * FROM localisation WHERE id = 0")
    fun observer(): Flow<Localisation?>
}
