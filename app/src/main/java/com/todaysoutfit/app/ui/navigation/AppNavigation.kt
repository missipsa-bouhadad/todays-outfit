package com.todaysoutfit.app.ui.navigation

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.todaysoutfit.app.R
import com.todaysoutfit.app.ui.calendrier.EcranCalendrier
import com.todaysoutfit.app.ui.garderobe.EcranAjoutVetement
import com.todaysoutfit.app.ui.garderobe.EcranGardeRobe
import com.todaysoutfit.app.ui.garderobe.PARAM_ID
import com.todaysoutfit.app.ui.meteo.EcranMeteo
import com.todaysoutfit.app.ui.partage.EcranPartage
import com.todaysoutfit.app.ui.tenues.BoutonEnregistrerTenue
import com.todaysoutfit.app.ui.tenues.ComposerTenueViewModel
import com.todaysoutfit.app.ui.tenues.EcranComposerTenue
import com.todaysoutfit.app.ui.tenues.EcranTenues
import com.todaysoutfit.app.ui.theme.TodaysOutfitTheme

// Routes du formulaire : vide pour ajouter, déjà rempli pour modifier
private const val ROUTE_AJOUT_VETEMENT = "ajout_vetement"
private const val MODIFICATION_VETEMENT = "modification_vetement"
// Les accolades sont remplacées par l'id du vêtement
private const val ROUTE_MODIFICATION_VETEMENT = "$MODIFICATION_VETEMENT/{$PARAM_ID}"

// Composer une tenue : vide pour une nouvelle, déjà remplie pour modifier
private const val ROUTE_COMPOSER_TENUE = "composer_tenue"
private const val MODIFICATION_TENUE = "modification_tenue"
private const val ROUTE_MODIFICATION_TENUE = "$MODIFICATION_TENUE/{$PARAM_ID}"

private val ROUTES_TENUE = setOf(ROUTE_COMPOSER_TENUE, ROUTE_MODIFICATION_TENUE)

// Les écrans en dehors des onglets
private val ROUTES_HORS_ONGLETS = setOf(
    ROUTE_AJOUT_VETEMENT,
    ROUTE_MODIFICATION_VETEMENT,
    ROUTE_COMPOSER_TENUE,
    ROUTE_MODIFICATION_TENUE,
)

// Je suis conscient que TopAppBar est expérimental (il peut changer) et j'accepte de l'utiliser
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    // L'objet qui change d'écran et retient l'écran affiché, même après une rotation
    val navController = rememberNavController()
    val ecranActuel by navController.currentBackStackEntryAsState()
    val routeActuelle = ecranActuel?.destination?.route
    // true : on affiche la flèche retour et on cache la barre du bas
    val horsOnglets = routeActuelle in ROUTES_HORS_ONGLETS
    // Le bouton retour du téléphone
    val retour = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(titreDe(routeActuelle))) },
                navigationIcon = {
                    if (horsOnglets) {
                        IconButton(
                            onClick = {
                                // Pour une tenue, la flèche fait comme le bouton retour : il peut revenir au nom
                                // ou demander une confirmation
                                if (routeActuelle in ROUTES_TENUE) retour?.onBackPressed()
                                else routeActuelle?.let { fermer(navController, it) }
                            },
                        ) {
                            Icon(painterResource(R.drawable.ic_retour), stringResource(R.string.retour))
                        }
                    }
                },
                actions = {
                    // Le même viewModel que l'écran : le bouton enregistre la tenue en cours
                    ecranActuel?.takeIf { routeActuelle in ROUTES_TENUE }?.let { ecran ->
                        BoutonEnregistrerTenue(viewModel(ecran, factory = ComposerTenueViewModel.Factory))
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
                    // Au clic sur le crayon : met la vraie valeur de l'id dans la route
                    onModifier = { id ->
                        navController.navigate("$MODIFICATION_VETEMENT/$id") { launchSingleTop = true }
                    },
                )
            }
            composable(Onglet.TENUES.route) {
                EcranTenues(
                    margeBas = margeBas,
                    onComposer = { navController.navigate(ROUTE_COMPOSER_TENUE) { launchSingleTop = true } },
                    onModifier = { id ->
                        navController.navigate("$MODIFICATION_TENUE/$id") { launchSingleTop = true }
                    },
                )
            }
            composable(Onglet.CALENDRIER.route) { EcranCalendrier() }
            composable(Onglet.PARTAGE.route) { EcranPartage() }
            composable(ROUTE_AJOUT_VETEMENT) {
                EcranAjoutVetement(onEnregistre = { fermer(navController, ROUTE_AJOUT_VETEMENT) })
            }
            composable(
                route = ROUTE_MODIFICATION_VETEMENT,
                // Déclare le paramètre id de la route : c'est un nombre. Sa vraie valeur est donnée par navigate(), au clic
                arguments = listOf(navArgument(PARAM_ID) { type = NavType.LongType }),
            ) {
                EcranAjoutVetement(onEnregistre = { fermer(navController, ROUTE_MODIFICATION_VETEMENT) })
            }
            composable(ROUTE_COMPOSER_TENUE) {
                EcranComposerTenue(
                    onFermer = { fermer(navController, ROUTE_COMPOSER_TENUE) },
                    onAjouterVetement = { navController.navigate(ROUTE_AJOUT_VETEMENT) { launchSingleTop = true } },
                )
            }
            composable(
                route = ROUTE_MODIFICATION_TENUE,
                arguments = listOf(navArgument(PARAM_ID) { type = NavType.LongType }),
            ) {
                EcranComposerTenue(
                    onFermer = { fermer(navController, ROUTE_MODIFICATION_TENUE) },
                    onAjouterVetement = { navController.navigate(ROUTE_AJOUT_VETEMENT) { launchSingleTop = true } },
                )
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
    ROUTE_MODIFICATION_VETEMENT -> R.string.modifier_vetement
    ROUTE_COMPOSER_TENUE -> R.string.composer_tenue
    ROUTE_MODIFICATION_TENUE -> R.string.modifier_tenue
    else -> Onglet.entries.first { it.route == route }.titre
}

@Preview
@Composable
private fun AppNavigationPreview() {
    TodaysOutfitTheme {
        AppNavigation()
    }
}
