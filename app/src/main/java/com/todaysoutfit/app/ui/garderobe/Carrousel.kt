package com.todaysoutfit.app.ui.garderobe

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.Vetement
import kotlin.math.abs
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

private val ESPACE_CARTES = 12.dp

// Les grandes cartes, qu'on fait glisser de droite à gauche
// marge : la marge de l'écran, que le carrousel dépasse pour aller jusqu'aux bords
@Composable
fun Carrousel(
    vetements: List<Vetement>,
    marge: Dp,
    onModifier: (Long) -> Unit,
    onSupprimer: (Long) -> Unit,
) {
    val position = rememberPagerState { vetements.size }
    // Sert à lancer le défilement depuis un clic
    val scope = rememberCoroutineScope()
    // L'id de la carte retournée, null si aucune ne l'est
    var retournee by rememberSaveable { mutableStateOf<Long?>(null) }

    // Changer de carte remet la photo devant. drop(1) : ignore la carte affichée au départ
    LaunchedEffect(position) {
        snapshotFlow { position.settledPage }.drop(1).collect { retournee = null }
    }

    Column {
        // BoxWithConstraints : donne la largeur disponible (maxWidth)
        BoxWithConstraints(Modifier.depasser(marge)) {
            val largeurCarte = largeurGrandeCarte(maxWidth)

            HorizontalPager(
                state = position,
                pageSize = PageSize.Fixed(largeurCarte),
                pageSpacing = ESPACE_CARTES,
                // La même marge des deux côtés : la carte en cours est au milieu
                contentPadding = PaddingValues(horizontal = (maxWidth - largeurCarte) / 2),
            ) { page ->
                val vetement = vetements[page]
                GrandeCarte(
                    vetement = vetement,
                    retournee = vetement.id == retournee,
                    avecBandeau = true,
                    onClic = {
                        if (page == position.currentPage) {
                            retournee = if (retournee == vetement.id) null else vetement.id
                        } else {
                            // Toucher une carte voisine l'amène au milieu
                            scope.launch { position.animateScrollToPage(page) }
                        }
                    },
                    onModifier = { onModifier(vetement.id) },
                    onSupprimer = { onSupprimer(vetement.id) },
                    modifier = Modifier.fillMaxWidth().graphicsLayer {
                        // 0 : carte en cours, 1 : carte de droite, -1 : carte de gauche
                        val distance = (page - position.currentPage - position.currentPageOffsetFraction).coerceIn(-1f, 1f)
                        // Les cartes voisines sont plus petites
                        scaleX = 1f - 0.14f * abs(distance)
                        scaleY = scaleX
                        // Elles rétrécissent vers la carte en cours, pour rester près d'elle
                        transformOrigin = TransformOrigin(if (distance > 0) 0f else 1f, 0.5f)
                    },
                    // Si la carte est au milieu, elle est active
                    active = page == position.currentPage,
                )
            }
        }
        // S'il y a plusieurs cartes, affiche le compteur (« 2 / 5 »)
        if (vetements.size > 1) Compteur(position)
    }
}

// « 2 / 5 » : la carte en cours et le nombre de cartes
@Composable
private fun Compteur(position: PagerState) {
    val numero = position.currentPage + 1
    val total = position.pageCount
    // TalkBack lit une phrase plutôt que « 2 / 5 »
    val description = stringResource(R.string.compteur_description, numero, total)
    Text(
        text = stringResource(R.string.compteur, numero, total),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .semantics { contentDescription = description },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleSmall,
    )
}

// Élargit l'élément de chaque côté, pour ignorer la marge de l'écran
private fun Modifier.depasser(marge: Dp) = layout { element, contraintes ->
    val largeur = contraintes.maxWidth + 2 * marge.roundToPx()
    val place = element.measure(contraintes.copy(minWidth = largeur, maxWidth = largeur))
    layout(contraintes.maxWidth, place.height) { place.place(-marge.roundToPx(), 0) }
}
