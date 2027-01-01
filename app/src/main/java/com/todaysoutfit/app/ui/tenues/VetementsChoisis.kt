package com.todaysoutfit.app.ui.tenues

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.ui.garderobe.bordurePointillee

private val TAILLE_CARTE = DpSize(84.dp, 108.dp)
private val ESPACE = 10.dp
private val MARGE = 16.dp
private val OMBRE = 3.dp

// Sur les cartes vides
private val DESSINS = listOf(R.drawable.dessin_tshirt, R.drawable.dessin_pantalon, R.drawable.dessin_chaussure)

// Les vêtements posés dans l'espace, sur une ligne qu'on peut cacher pour voir toute la tenue
@Composable
fun VetementsChoisis(
    vetements: List<Vetement>, // dans l'ordre où on les a ajoutés
    selection: Long?,
    visible: Boolean,
    onVisible: (Boolean) -> Unit,
    onSelectionner: (Long) -> Unit,
    onRetirer: (Long) -> Unit,
    onAjouter: () -> Unit,
) {
    val etatListe = rememberLazyListState()
    // Un vêtement de plus : on va au bout de la ligne pour le montrer
    var nombre by rememberSaveable { mutableIntStateOf(vetements.size) }
    LaunchedEffect(vetements.size) {
        if (vetements.size > nombre) etatListe.animateScrollToItem(vetements.size)
        nombre = vetements.size
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BoutonCacher(visible, onClic = { onVisible(!visible) })
        AnimatedVisibility(visible, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // Les places de vêtements visibles sans défiler, après la carte pour ajouter
                val places = ((maxWidth - MARGE * 2 + ESPACE) / (TAILLE_CARTE.width + ESPACE)).toInt() - 1
                LazyRow(
                    state = etatListe,
                    // En haut et en bas : la place de l'ombre
                    contentPadding = PaddingValues(horizontal = MARGE, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(ESPACE),
                ) {
                    item { CarteAjouter(onAjouter) }
                    items(vetements, key = { it.id }) { vetement ->
                        CarteChoisie(
                            vetement = vetement,
                            selectionnee = vetement.id == selection,
                            onSelectionner = { onSelectionner(vetement.id) },
                            onRetirer = { onRetirer(vetement.id) },
                        )
                    }
                    // Des cartes vides pour les places qui restent. Une fois la ligne remplie, il n'y en a plus
                    items((vetements.size until places).toList()) { place ->
                        CarteVide(DESSINS[place % DESSINS.size], onAjouter)
                    }
                }
            }
        }
    }
}

// Une flèche vers le bas pour cacher les vêtements, vers le haut pour les revoir
@Composable
private fun BoutonCacher(visible: Boolean, onClic: () -> Unit) {
    Surface(onClic, shape = CircleShape, color = MaterialTheme.colorScheme.primary, shadowElevation = OMBRE) {
        Icon(
            painterResource(R.drawable.ic_fleche_haut),
            stringResource(if (visible) R.string.cacher_vetements else R.string.afficher_vetements),
            Modifier.padding(horizontal = 20.dp, vertical = 4.dp).size(24.dp).rotate(if (visible) 180f else 0f),
        )
    }
}

@Composable
private fun CarteAjouter(onClic: () -> Unit) {
    Surface(
        onClick = onClic,
        modifier = Modifier.size(TAILLE_CARTE),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        shadowElevation = OMBRE,
    ) {
        Column(
            Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Icon(painterResource(R.drawable.ic_ajouter_vetement), contentDescription = null)
            Text(
                stringResource(R.string.ajouter_vetement),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

// La place d'un futur vêtement. La toucher ouvre aussi la garde-robe
@Composable
private fun CarteVide(@DrawableRes dessin: Int, onClic: () -> Unit) {
    val couleurs = MaterialTheme.colorScheme
    val forme = RoundedCornerShape(16.dp)
    Box(
        Modifier
            .size(TAILLE_CARTE)
            .clip(forme)
            .background(couleurs.surfaceContainer)
            .bordurePointillee(couleurs.outline.copy(alpha = 0.5f), forme)
            // La carte pour ajouter dit déjà la même chose à TalkBack
            .clickable(onClick = onClic)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(dessin),
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = couleurs.outline.copy(alpha = 0.6f),
        )
    }
}

// Toucher la carte sélectionne le vêtement dans l'espace, la croix le retire de la tenue
@Composable
private fun CarteChoisie(
    vetement: Vetement,
    selectionnee: Boolean,
    onSelectionner: () -> Unit,
    onRetirer: () -> Unit,
) {
    val couleurs = MaterialTheme.colorScheme
    Surface(
        onClick = onSelectionner,
        modifier = Modifier.size(TAILLE_CARTE),
        shape = RoundedCornerShape(16.dp),
        color = couleurs.surface,
        shadowElevation = OMBRE,
        border = if (selectionnee) BorderStroke(2.dp, couleurs.primary) else null,
    ) {
        Box {
            PhotoCarte(vetement)
            // Décalée : son dessin est plus petit que sa place pour le doigt
            CroixRetirer(onRetirer, Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-6).dp))
        }
    }
}
