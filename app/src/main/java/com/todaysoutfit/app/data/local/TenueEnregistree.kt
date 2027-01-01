package com.todaysoutfit.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tenue_enregistree")
data class TenueEnregistree(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    // Une tenue supprimée est masquée, pas effacée, pour garder l'historique
    val supprime: Boolean = false,
)

// Un vêtement d'une tenue, et sa place dans l'espace
@Entity(
    tableName = "tenue_enregistree_vetement",
    // Un vêtement est une seule fois dans une tenue
    primaryKeys = ["tenueId", "vetementId"],
    foreignKeys = [
        ForeignKey(TenueEnregistree::class, parentColumns = ["id"], childColumns = ["tenueId"]),
        ForeignKey(Vetement::class, parentColumns = ["id"], childColumns = ["vetementId"]),
    ],
    indices = [Index("vetementId")],
)
data class TenueEnregistreeVetement(
    val tenueId: Long,
    val vetementId: Long,
    // x, y et taille sont mesurés avec la largeur de l'espace (1 : toute la largeur), pas en pixels
    // La tenue garde ainsi la même disposition, en grand comme en petit
    val x: Float, // du bord gauche au centre du vêtement
    val y: Float, // du haut au centre du vêtement. Peut dépasser 1 : l'espace est plus haut que large
    val taille: Float, // le plus grand côté
    val rotation: Float, // en degrés
    val ordre: Int, // le plus grand est devant les autres
)
