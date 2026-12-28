package com.todaysoutfit.app.ui.garderobe

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.EtapeRetrait
import kotlinx.coroutines.delay

// Prend tout l'écran pendant le retrait du fond, puis montre la photo avant et après
// Le bouton retour d'Android annule
@Composable
fun FenetreRetraitFond(
    retrait: EtatRetrait,
    photo: String?,
    texteValider: String,
    onValider: (String) -> Unit,
    onAnnuler: () -> Unit,
    onReessayer: () -> Unit,
) {
    // decorFitsSystemWindows = false : la fenêtre passe aussi derrière les barres d'Android
    val proprietes = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    Dialog(onAnnuler, proprietes) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Vert derrière la barre d'état, comme dans le reste de l'app
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .background(MaterialTheme.colorScheme.surface)
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            when (retrait) {
                is EtatRetrait.EnCours -> {
                    Attente(retrait.etape, Modifier.weight(1f))
                    FilledTonalButton(onAnnuler, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.annuler))
                    }
                }
                is EtatRetrait.Termine -> {
                    Titre(R.string.retrait_termine)
                    Apercu(photo, stringResource(R.string.avant), Modifier.weight(1f))
                    Apercu(retrait.photoSansFond, stringResource(R.string.apres), Modifier.weight(1f))
                    DeuxBoutons(onAnnuler, texteValider) { onValider(retrait.photoSansFond) }
                }
                is EtatRetrait.Echec -> {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Titre(
                            titre = R.string.retrait_echec,
                            explication = if (retrait.modeleAbsent) R.string.retrait_sans_internet else R.string.retrait_conseil,
                        )
                    }
                    DeuxBoutons(onAnnuler, stringResource(R.string.reessayer), onReessayer)
                }
            }
        }
    }
}

// Un cintre au milieu d'un cercle qui tourne, et le texte de l'étape en cours
@Composable
private fun Attente(etape: EtapeRetrait, modifier: Modifier) {
    // Le texte s'éclaircit puis redevient foncé, sans fin : on voit que l'app travaille
    val opacite by rememberInfiniteTransition().animateFloat(
        initialValue = 1f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
    )

    // Si une étape dure, on change le texte : l'app n'a pas l'air bloquée
    val texte by produceState(etape.texte, etape) {
        value = etape.texte
        if (etape == EtapeRetrait.DECOUPE) {
            delay(4000)
            value = R.string.retrait_patience
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(112.dp))
            Icon(
                painterResource(R.drawable.ic_garde_robe),
                contentDescription = null,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    .padding(20.dp)
                    .size(48.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        // AnimatedContent : l'ancien texte s'efface pendant que le nouveau apparaît
        AnimatedContent(
            targetState = texte,
            // liveRegion : TalkBack lit le nouveau texte dès qu'il change
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            contentAlignment = Alignment.Center,
        ) { texteAffiche ->
            Text(
                text = stringResource(texteAffiche),
                modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = opacite },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

private val EtapeRetrait.texte
    get() = when (this) {
        EtapeRetrait.DEBUT -> R.string.retrait_debut
        EtapeRetrait.TELECHARGEMENT -> R.string.retrait_telechargement
        EtapeRetrait.DECOUPE -> R.string.retrait_decoupe
        EtapeRetrait.FINITION -> R.string.retrait_finition
    }

// Le titre, et une phrase d'explication si besoin
@Composable
private fun Titre(titre: Int, explication: Int? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(titre),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge,
        )
        if (explication != null) {
            Text(
                text = stringResource(explication),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

// Une photo, avec « Avant » ou « Après » au-dessus
@Composable
private fun Apercu(photo: String?, legende: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            // Un fond coloré : on voit bien ce qui a été retiré, même autour d'un vêtement blanc
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = legende,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.labelLarge,
        )
        AsyncImage(
            model = photo,
            contentDescription = null, // la légende suffit
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentScale = ContentScale.Fit,
        )
    }
}

// « Annuler » à gauche, l'autre action à droite, de la même taille
@Composable
private fun DeuxBoutons(onAnnuler: () -> Unit, texte: String, onClic: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledTonalButton(onClick = onAnnuler, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.annuler))
        }
        Button(onClick = onClic, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
            Text(texte)
        }
    }
}
