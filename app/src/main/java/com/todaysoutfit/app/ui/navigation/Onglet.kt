package com.todaysoutfit.app.ui.navigation

import com.todaysoutfit.app.R

// Les onglets de la barre du bas
// route : le nom de l'écran pour Navigation Compose
enum class Onglet(
    val route: String,
    val titre: Int,
    val icone: Int,
) {
    METEO("meteo", R.string.onglet_meteo, R.drawable.ic_meteo),
    GARDE_ROBE("garde_robe", R.string.onglet_garde_robe, R.drawable.ic_garde_robe),
    TENUES("tenues", R.string.onglet_tenues, R.drawable.ic_tenues),
    CALENDRIER("calendrier", R.string.onglet_calendrier, R.drawable.ic_calendrier),
    PARTAGE("partage", R.string.onglet_partage, R.drawable.ic_partage),
}
