package com.todaysoutfit.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison

@Entity(tableName = "vetement")
data class Vetement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // Chemin de la photo
    val photo: String,
    val categorie: Categorie,
    // Une liste a besoin d'un convertisseur pour être enregistrée (Convertisseurs.kt) en BDD
    val saisons: List<Saison>,
    val nom: String? = null,
    val couleur: String? = null,
    val chaleur: Chaleur,
    val impermeable: Boolean = false,
    // Un vêtement supprimé est masqué, pas effacé, pour garder l'historique
    // Room enregistre false comme 0 et true comme 1 dans la base
    val supprime: Boolean = false,
)
