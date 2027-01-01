package com.todaysoutfit.app.ui.tenues

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.TenueComplete
import com.todaysoutfit.app.ui.garderobe.BoutonAjout
import com.todaysoutfit.app.ui.theme.MARGE_HAUT
import kotlin.math.abs
import kotlinx.coroutines.launch

// La place de la tenue en cours, par rapport à la largeur de l'écran. Le reste montre les voisines
private const val LARGEUR_TENUE = 0.66f

// La tenue en cours en grand. La précédente et la suivante dépassent sur les côtés, en plus petit
@Composable
fun CarrouselTenues(
    tenues: List<TenueComplete>,
    etatPager: PagerState,
    largeur: Dp, // celle de l'écran
    marge: Dp,
    onOuvrir: (Long) -> Unit,
    onComposer: () -> Unit,
    enTete: @Composable () -> Unit, // au-dessus de la tenue
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    // Si la liste vient de raccourcir, currentPage n'est pas encore à jour
    val enCours = etatPager.currentPage.coerceAtMost(tenues.lastIndex)
    val largeurTenue = (largeur * LARGEUR_TENUE).coerceAtMost(400.dp)

    Column(modifier) {
        Box(Modifier.padding(start = marge, top = MARGE_HAUT, end = marge)) { enTete() }
        Box(Modifier.weight(1f)) {
            HorizontalPager(
                state = etatPager,
                modifier = Modifier.fillMaxSize(),
                // La même marge des deux côtés : la tenue en cours est au milieu
                contentPadding = PaddingValues(horizontal = (largeur - largeurTenue) / 2),
                pageSize = PageSize.Fixed(largeurTenue),
                // Un petit glissement suffit pour changer de tenue, même lent
                flingBehavior = PagerDefaults.flingBehavior(etatPager, snapPositionalThreshold = 0.1f),
                key = { tenues[it].tenue.id },
            ) { page ->
                TenueAffichee(
                    tenue = tenues[page],
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // 0 : tenue en cours, 1 : celle de droite, -1 : celle de gauche
                            val distance = (page - etatPager.currentPage - etatPager.currentPageOffsetFraction).coerceIn(-1f, 1f)
                            scaleX = 1f - 0.35f * abs(distance)
                            scaleY = scaleX
                            alpha = 1f - 0.5f * abs(distance)
                            // Les voisines rétrécissent vers la tenue en cours, pour rester visibles
                            transformOrigin = TransformOrigin(if (distance > 0) 0f else 1f, 0.5f)
                        }
                        // Toucher une voisine l'amène au milieu
                        .clickable(interactionSource = null, indication = null, enabled = page != enCours) {
                            scope.launch { etatPager.animateScrollToPage(page) }
                        }
                        // TalkBack lit seulement le nom de la tenue
                        .clearAndSetSemantics { contentDescription = tenues[page].tenue.nom }
                        .padding(top = 8.dp, bottom = 16.dp),
                )
            }
            BoutonFleche(
                description = stringResource(R.string.agrandir_tenue),
                onClic = { onOuvrir(tenues[enCours].tenue.id) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = marge, bottom = 16.dp),
            )
        }
        Text(
            text = tenues[enCours].tenue.nom,
            modifier = Modifier.fillMaxWidth().padding(start = marge, end = marge, bottom = 16.dp),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleLarge,
        )
        BoutonAjout(stringResource(R.string.creer_tenue), onComposer)
    }
}

// Le bouton vert avec une flèche : vers l'extérieur pour agrandir, vers l'intérieur pour fermer
@Composable
fun BoutonFleche(description: String, onClic: () -> Unit, modifier: Modifier, versInterieur: Boolean = false) {
    BoutonIcone(R.drawable.ic_agrandir, description, onClic, modifier, rotation = if (versInterieur) 180f else 0f)
}

// Une icône dans un carré vert
@Composable
fun BoutonIcone(icone: Int, description: String, onClic: () -> Unit, modifier: Modifier = Modifier, rotation: Float = 0f) {
    Surface(onClic, modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primary) {
        Icon(painterResource(icone), description, Modifier.padding(12.dp).rotate(rotation))
    }
}
