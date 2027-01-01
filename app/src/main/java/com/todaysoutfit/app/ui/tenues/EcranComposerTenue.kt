package com.todaysoutfit.app.ui.tenues

import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.todaysoutfit.app.R
import com.todaysoutfit.app.ui.garderobe.Message
import com.todaysoutfit.app.ui.garderobe.TexteErreur

@Composable
fun EcranComposerTenue(
    onEnregistre: () -> Unit,
    onAjouterVetement: () -> Unit,
    viewModel: ComposerTenueViewModel = viewModel(factory = ComposerTenueViewModel.Factory),
) {
    val formulaire by viewModel.formulaire.collectAsState()

    GarderVertical()

    // Une fois la tenue enregistrée, on quitte l'écran
    LaunchedEffect(formulaire.enregistre) {
        if (formulaire.enregistre) onEnregistre()
    }

    if (formulaire.nomValide) {
        // Le retour ramène d'abord au nom
        BackHandler(onBack = viewModel::revenirAuNom)
        EtapeVetements(formulaire, viewModel, onAjouterVetement)
    } else {
        EtapeNom(formulaire.nom, viewModel::changerNom, onSuivant = viewModel::validerNom)
    }
}

// Bloque l'écran à la verticale : en tournant, l'espace changerait de forme et la tenue aussi
@Composable
private fun GarderVertical() {
    val activite = LocalActivity.current ?: return
    DisposableEffect(activite) {
        activite.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose {
            // Pas pendant la rotation elle-même : l'écran est recréé et doit rester bloqué
            if (!activite.isChangingConfigurations) {
                activite.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }
}

// Le bouton de la barre du haut. Il apparaît à la deuxième étape
@Composable
fun BoutonEnregistrerTenue(viewModel: ComposerTenueViewModel) {
    val formulaire by viewModel.formulaire.collectAsState()
    if (!formulaire.nomValide) return
    val couleur = MaterialTheme.colorScheme.onPrimary
    TextButton(
        onClick = viewModel::enregistrer,
        enabled = formulaire.vetementsPoses.isNotEmpty(),
        colors = ButtonDefaults.textButtonColors(
            contentColor = couleur,
            disabledContentColor = couleur.copy(alpha = 0.5f),
        ),
    ) {
        Text(stringResource(R.string.enregistrer))
    }
}

// La deuxième étape : la tenue prend tout l'écran, et passe sous les cartes des vêtements choisis
// L'écran ne défile pas : cela gênerait le déplacement des vêtements
@Composable
private fun EtapeVetements(
    formulaire: FormulaireTenue,
    viewModel: ComposerTenueViewModel,
    onAjouterVetement: () -> Unit,
) {
    val gardeRobe by viewModel.gardeRobe.collectAsState()
    var menuOuvert by rememberSaveable { mutableStateOf(false) }
    var ligneVisible by rememberSaveable { mutableStateOf(true) }
    // null : la base n'a pas encore répondu
    val vetements = gardeRobe ?: return

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        if (vetements.isEmpty()) {
            Box(Modifier.align(Alignment.Center)) { Message(stringResource(R.string.garde_robe_vide)) }
        } else {
            EspaceTenue(
                vetementsPoses = formulaire.vetementsPoses,
                selection = formulaire.selection,
                onSelectionner = viewModel::selectionner,
                onDeselectionner = viewModel::deselectionner,
                onDeplacer = viewModel::deplacer,
                onTransformer = viewModel::transformer,
                onRetirer = viewModel::retirer,
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { viewModel.changerHauteur(it.height.toFloat() / it.width) },
            )
        }
        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (formulaire.echec) TexteErreur(stringResource(R.string.erreur_enregistrement_tenue))
            VetementsChoisis(
                vetements = formulaire.choisis,
                selection = formulaire.selection,
                visible = ligneVisible,
                onVisible = { ligneVisible = it },
                onSelectionner = viewModel::selectionner,
                onRetirer = viewModel::retirer,
                // Rien à choisir si la garde-robe est vide : on ouvre le formulaire
                onAjouter = { if (vetements.isEmpty()) onAjouterVetement() else menuOuvert = true },
            )
        }
    }
    if (menuOuvert) {
        MenuVetements(
            // Les vêtements d'une même catégorie restent ensemble
            vetements = vetements.sortedBy { it.categorie },
            dansLaTenue = formulaire.choisis.map { it.id }.toSet(),
            onBasculer = viewModel::basculer,
            onFermer = { menuOuvert = false },
        )
    }
}
