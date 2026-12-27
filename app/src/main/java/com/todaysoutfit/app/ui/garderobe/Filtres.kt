package com.todaysoutfit.app.ui.garderobe

import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import java.io.Serializable

// Les filtres choisis par l'utilisateur dans la garde-robe
data class Filtres(
    val categorie: Categorie? = null,
    val saisons: Set<Saison> = emptySet(),
    val chaleur: Chaleur? = null,
    val impermeable: Boolean = false,
) : Serializable { // Serializable : permet à rememberSaveable (dans MenuFiltres.kt) de garder les filtres pendant une rotation
    // Le nombre de choix faits
    val nombre: Int
        get() = listOf(categorie != null, chaleur != null, impermeable).count { it } + saisons.size

    // Est-ce que le vêtement respecte les filtres choisis ?
    fun accepte(vetement: Vetement): Boolean =
        (categorie == null || vetement.categorie == categorie) &&
            (saisons.isEmpty() || vetement.saisons.any { it in saisons }) &&
            (chaleur == null || vetement.chaleur == chaleur) &&
            (!impermeable || vetement.impermeable)
}
