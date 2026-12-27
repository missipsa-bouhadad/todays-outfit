package com.todaysoutfit.app.ui.garderobe

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R

// Le menu des filtres, qui sort du bas de l'écran
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuFiltres(filtres: Filtres, onAppliquer: (Filtres) -> Unit, onFermer: () -> Unit) {
    // Quand choix change, Compose redessine le menu (filtres : la valuer de départ)
    var choix by rememberSaveable { mutableStateOf(filtres) }
    // true quand on a tiré la barre vers le haut
    var agrandi by rememberSaveable { mutableStateOf(false) }
    // Passe d'une hauteur à l'autre en douceur
    val hauteur by animateDpAsState(hauteurMenu(agrandi))

    ModalBottomSheet(
        // Que faire quand l'utilisateur veut fermer le menu sans toucher un de nos boutons ?
        onDismissRequest = onFermer,
        // Le menu s'ouvre directement à sa hauteur, sans étape intermédiaire
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { Barre(agrandi, onAgrandir = { agrandi = it }) },
    ) {
        // max : une limite. Si le contenu est plus petit, le menu prend juste la taille du contenu
        Column(Modifier.heightIn(max = hauteur)) {
            Titre()
            // Seuls les choix défilent : le titre et les boutons restent visibles
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                ChoixCaracteristiques(
                    categorie = choix.categorie,
                    saisons = choix.saisons,
                    chaleur = choix.chaleur,
                    impermeable = choix.impermeable,
                    // Toucher un choix déjà fait l'enlève
                    onCategorie = { choix = choix.copy(categorie = if (it == choix.categorie) null else it) },
                    onSaison = { choix = choix.copy(saisons = if (it in choix.saisons) choix.saisons - it else choix.saisons + it) },
                    onChaleur = { choix = choix.copy(chaleur = if (it == choix.chaleur) null else it) },
                    onImpermeable = { choix = choix.copy(impermeable = it) },
                )
            }
            HorizontalDivider()
            Boutons(
                onEffacer = {
                    onAppliquer(Filtres())
                    onFermer()
                },
                onFiltrer = {
                    onAppliquer(choix)
                    onFermer()
                },
            )
        }
    }
}

// La petite barre du haut (vers le haut : agrandir le menu. Vers le bas : le réduire).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Barre(agrandi: Boolean, onAgrandir: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(agrandi) {
                awaitEachGesture {
                    val doigt = awaitFirstDown(requireUnconsumed = false)
                    var versLeHaut = false
                    val glissement = awaitVerticalTouchSlopOrCancellation(doigt.id) { mouvement, distance ->
                        versLeHaut = distance < 0
                        // consume : c'est nous qui gérons ce cas (agrandir ou réduire) Sinon, c'est Material qui gère et lui il ferme le menu !
                        if (versLeHaut || agrandi) mouvement.consume()
                    }
                    if (glissement != null) {
                        // Attend que le doigt se lève
                        verticalDrag(glissement.id) { it.consume() }
                        onAgrandir(versLeHaut)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.primary)
    }
}

// Calcule la hauteur maximale du menu : 40 % de l'écran, ou 75 % une fois agrandi
// Jamais moins de 320 dp, sinon on ne verrait presque aucun choix sur un téléphone couché
@Composable
private fun hauteurMenu(agrandi: Boolean): Dp {
    val hauteurEcran = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    return (hauteurEcran * if (agrandi) 0.75f else 0.4f).coerceAtLeast(320.dp)
}

@Composable
private fun Titre() {
    Text(
        text = stringResource(R.string.filtres),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).semantics { heading() },
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun Boutons(onEffacer: () -> Unit, onFiltrer: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FilledTonalButton(onClick = onEffacer, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.effacer))
        }
        Button(onClick = onFiltrer, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.filtrer))
        }
    }
}
