package com.todaysoutfit.app.data.local

import androidx.room.TypeConverter
import com.todaysoutfit.app.domain.Saison

// SQLite ne sait pas enregistrer une liste : on la transforme en texte (ex. "AUTOMNE,HIVER")
class Convertisseurs {
    @TypeConverter
    fun saisonsVersTexte(saisons: List<Saison>): String = saisons.joinToString(",") { it.name }

    @TypeConverter
    fun texteVersSaisons(texte: String): List<Saison> =
        if (texte.isEmpty()) emptyList() else texte.split(",").map { Saison.valueOf(it) }
}
