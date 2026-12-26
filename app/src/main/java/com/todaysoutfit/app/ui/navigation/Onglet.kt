package com.todaysoutfit.app.ui.navigation

import com.todaysoutfit.app.R

// Les onglets de la barre du bas
// route : le nom de l'écran pour Navigation Compose
// iconePleine : l'icône quand l'onglet est choisi (uniquement le cintre qui n'a pas de version pleine)
enum class Onglet(
    val route: String,
    val titre: Int,
    val icone: Int,
    val iconePleine: Int,
) {
    METEO("meteo", R.string.onglet_meteo, R.drawable.ic_meteo, R.drawable.ic_meteo_plein),
    GARDE_ROBE("garde_robe", R.string.onglet_garde_robe, R.drawable.ic_garde_robe, R.drawable.ic_garde_robe),
    TENUES("tenues", R.string.onglet_tenues, R.drawable.ic_tenues, R.drawable.ic_tenues_plein),
    CALENDRIER("calendrier", R.string.onglet_calendrier, R.drawable.ic_calendrier, R.drawable.ic_calendrier_plein),
    PARTAGE("partage", R.string.onglet_partage, R.drawable.ic_partage, R.drawable.ic_partage_plein),
}
