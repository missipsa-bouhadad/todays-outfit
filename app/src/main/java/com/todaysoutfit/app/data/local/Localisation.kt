package com.todaysoutfit.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Dernière position connue, conservée pour réutiliser la météo hors ligne.
@Entity(tableName = "localisation")
data class Localisation(
    // Une seule ligne : la position courante de l'appareil.
    @PrimaryKey val id: Int = 0,
    val latitude: Double,
    val longitude: Double,
    // Date de réception, en millisecondes depuis l'epoch.
    val dateReception: Long,
)
