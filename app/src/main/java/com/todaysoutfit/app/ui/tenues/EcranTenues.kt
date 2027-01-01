package com.todaysoutfit.app.ui.tenues

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.TenueComplete
import com.todaysoutfit.app.ui.garderobe.Affichage
import com.todaysoutfit.app.ui.garderobe.BoutonAffichage
import com.todaysoutfit.app.ui.garderobe.BoutonAjout
import com.todaysoutfit.app.ui.garderobe.ConfirmationSuppression
import com.todaysoutfit.app.ui.garderobe.Message
import com.todaysoutfit.app.ui.theme.MARGE_HAUT

private val MARGE_COTES = 24.dp

@Composable
fun EcranTenues(
    // La hauteur cachée par la barre du bas : le fond passe derrière, le reste s'arrête au-dessus
    margeBas: Dp,
    onComposer: () -> Unit,
    onModifier: (Long) -> Unit,
    viewModel: TenuesViewModel = viewModel(factory = TenuesViewModel.Factory),
) {
    val tenues by viewModel.tenues.collectAsState()
    val echec by viewModel.echec.collectAsState()
    // L'id de la tenue affichée en grand, null si aucune ne l'est
    var agrandie by rememberSaveable { mutableStateOf<Long?>(null) }
    // L'id de la tenue à supprimer, en attendant la confirmation
    var aSupprimer by rememberSaveable { mutableStateOf<Long?>(null) }
    val fond = Brush.verticalGradient(
        listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceContainer),
    )

    // BoxWithConstraints : donne la largeur de l'écran (maxWidth), pour centrer les tenues
    BoxWithConstraints(Modifier.fillMaxSize().background(fond)) {
        // null : la base n'a pas encore répondu, on n'affiche rien
        tenues?.let { liste ->
            if (liste.isEmpty()) {
                Column(Modifier.padding(top = MARGE_HAUT)) {
                    Message(stringResource(R.string.aucune_tenue))
                    BoutonAjout(stringResource(R.string.composer_tenue), onComposer)
                }
            } else {
                Tenues(
                    tenues = liste,
                    largeur = maxWidth,
                    margeBas = margeBas,
                    onComposer = onComposer,
                    onOuvrir = { agrandie = it },
                )
            }
        }
    }

    tenues?.find { it.tenue.id == agrandie }?.let { tenue ->
        DetailTenue(
            tenue = tenue,
            echec = echec,
            onRenommer = { nom -> viewModel.renommer(tenue.tenue.id, nom) },
            onModifier = {
                agrandie = null
                viewModel.oublierEchec()
                onModifier(tenue.tenue.id)
            },
            onSupprimer = { aSupprimer = tenue.tenue.id },
            onFermer = {
                agrandie = null
                viewModel.oublierEchec()
            },
        )
    }

    aSupprimer?.let { id ->
        ConfirmationSuppression(
            titre = stringResource(R.string.confirmer_suppression_tenue),
            consequence = stringResource(R.string.consequence_suppression_tenue),
            onConfirmer = {
                // Le détail se ferme tout seul quand la tenue n'est plus dans la liste
                viewModel.supprimer(id)
                aSupprimer = null
            },
            onAnnuler = { aSupprimer = null },
        )
    }
}

// Une tenue à la fois en grand, ou toutes en grille
@Composable
private fun Tenues(
    tenues: List<TenueComplete>,
    largeur: Dp,
    margeBas: Dp,
    onComposer: () -> Unit,
    onOuvrir: (Long) -> Unit,
) {
    var affichage by rememberSaveable { mutableStateOf(Affichage.CARROUSEL) }
    // Gardé ici : on retrouve la même tenue en revenant de la grille
    val etatPager = rememberPagerState { tenues.size }
    val etatGrille = rememberLazyGridState()

    // Une nouvelle tenue est la première de la liste : on la montre tout de suite
    val plusRecente = tenues.first().tenue.id
    var dejaMontree by rememberSaveable { mutableLongStateOf(plusRecente) }
    LaunchedEffect(plusRecente) {
        if (plusRecente > dejaMontree) {
            etatPager.requestScrollToPage(0)
            etatGrille.requestScrollToItem(0)
        }
        dejaMontree = plusRecente
    }

    if (affichage == Affichage.GRILLE) {
        Box(Modifier.fillMaxSize()) {
            GrilleTenues(
                tenues = tenues,
                etat = etatGrille,
                // En bas : la place du bouton, pour qu'il ne cache pas la dernière carte
                marges = PaddingValues(MARGE_COTES, MARGE_HAUT, MARGE_COTES, margeBas + 88.dp),
                onOuvrir = onOuvrir,
            ) {
                EnTete(tenues.size, pluralStringResource(R.plurals.tenues, tenues.size), affichage, { affichage = it })
            }
            FloatingActionButton(
                onClick = onComposer,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = MARGE_COTES, bottom = margeBas + 16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                Icon(painterResource(R.drawable.ic_ajouter), stringResource(R.string.creer_tenue))
            }
        }
        return
    }

    CarrouselTenues(
        tenues = tenues,
        etatPager = etatPager,
        largeur = largeur,
        marge = MARGE_COTES,
        onOuvrir = onOuvrir,
        onComposer = onComposer,
        enTete = {
            EnTete(
                nombre = etatPager.currentPage.coerceAtMost(tenues.lastIndex) + 1,
                texte = pluralStringResource(R.plurals.sur_tenues, tenues.size, tenues.size),
                affichage = affichage,
                onAffichage = { affichage = it },
            )
        },
        modifier = Modifier.fillMaxSize().padding(bottom = margeBas + 8.dp),
    )
}

// Un grand nombre et un petit texte, avec l'icône pour changer d'affichage à droite
@Composable
private fun EnTete(
    nombre: Int,
    texte: String,
    affichage: Affichage,
    onAffichage: (Affichage) -> Unit,
) {
    Row {
        Column(Modifier.weight(1f)) {
            Text("$nombre", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineLarge)
            Text(texte, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        BoutonAffichage(affichage, onAffichage, fond = MaterialTheme.colorScheme.surface)
    }
}
