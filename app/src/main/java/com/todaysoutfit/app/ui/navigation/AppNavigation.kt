package com.todaysoutfit.app.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.todaysoutfit.app.R
import com.todaysoutfit.app.ui.calendrier.EcranCalendrier
import com.todaysoutfit.app.ui.garderobe.EcranAjoutVetement
import com.todaysoutfit.app.ui.garderobe.EcranGardeRobe
import com.todaysoutfit.app.ui.meteo.EcranMeteo
import com.todaysoutfit.app.ui.partage.EcranPartage
import com.todaysoutfit.app.ui.tenues.EcranTenues
import com.todaysoutfit.app.ui.theme.TodaysOutfitTheme

// Route du formulaire
private const val ROUTE_AJOUT_VETEMENT = "ajout_vetement"

// Je suis conscient que TopAppBar est expérimental (il peut changer) et j'accepte de l'utiliser
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    // L'objet qui change d'écran et retient l'écran affiché, même après une rotation
    val navController = rememberNavController()
    val ecranActuel by navController.currentBackStackEntryAsState()
    val routeActuelle = ecranActuel?.destination?.route
    // true : on affiche la flèche retour et on cache la barre du bas
    val horsOnglets = routeActuelle == ROUTE_AJOUT_VETEMENT

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(titreDe(routeActuelle))) },
                navigationIcon = {
                    if (horsOnglets) {
                        IconButton(onClick = { fermer(navController, routeActuelle) }) {
                            Icon(painterResource(R.drawable.ic_retour), stringResource(R.string.retour))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = {
            if (!horsOnglets) {
                BarreNavigation(
                    routeActuelle = routeActuelle,
                    onOngletChoisi = { onglet ->
                        navController.navigate(onglet.route) {
                            // Ferme l'onglet précédent (le bouton retour ramène à la météo)
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            // Il évite d'ouvrir une deuxième copie de l'écran déjà affiché
                            launchSingleTop = true
                            // On retrouve l'onglet comme on l'avait laissé
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) {
        // marges : hauteurs de topBar et bottomBar, calculées par Scaffold
        marges ->
        val sens = LocalLayoutDirection.current
        // Tous les écrans commencent sous la barre du haut et vont jusqu'en bas du téléphone
        val margesSansBas = PaddingValues(
            start = marges.calculateStartPadding(sens),
            top = marges.calculateTopPadding(),
            end = marges.calculateEndPadding(sens),
        )
        // La hauteur cachée par la barre du bas : les écrans qui défilent la laissent libre à la fin
        val margeBas = marges.calculateBottomPadding()

        // Affiche l'écran qui correspond à la route actuelle
        NavHost(
            navController = navController,
            startDestination = Onglet.METEO.route,
            modifier = Modifier.padding(margesSansBas).consumeWindowInsets(margesSansBas),
        ) {
            composable(Onglet.METEO.route) { EcranMeteo() }
            composable(Onglet.GARDE_ROBE.route) {
                EcranGardeRobe(
                    margeBas = margeBas,
                    onAjouter = { navController.navigate(ROUTE_AJOUT_VETEMENT) { launchSingleTop = true } },
                )
            }
            composable(Onglet.TENUES.route) { EcranTenues() }
            composable(Onglet.CALENDRIER.route) { EcranCalendrier() }
            composable(Onglet.PARTAGE.route) { EcranPartage() }
            composable(ROUTE_AJOUT_VETEMENT) {
                EcranAjoutVetement(onEnregistre = { fermer(navController, ROUTE_AJOUT_VETEMENT) })
            }
        }
    }
}

// Ferme l'écran de cette route et revient au précédent (sans effet s'il est déjà fermé)
private fun fermer(navController: NavController, route: String) {
    navController.popBackStack(route, inclusive = true)
}

// Le titre affiché dans la barre du haut
private fun titreDe(route: String?): Int = when (route) {
    null, Onglet.METEO.route -> R.string.app_name
    ROUTE_AJOUT_VETEMENT -> R.string.ajouter_vetement
    else -> Onglet.entries.first { it.route == route }.titre
}

@Preview
@Composable
private fun AppNavigationPreview() {
    TodaysOutfitTheme {
        AppNavigation()
    }
}
