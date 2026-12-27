package com.todaysoutfit.app.ui.garderobe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.domain.Chaleur

// La carte en grand, dans le carrousel ou ouverte depuis la grille (la photo devant, les infos au dos)

private const val DUREE_RETOURNEMENT = 500
private val HAUTEUR_GRANDE_CARTE = 420.dp

// Moins large que l'écran : dans le carrousel, on voit un bout des cartes voisines
fun largeurGrandeCarte(largeurEcran: Dp): Dp = (largeurEcran * 0.72f).coerceAtMost(320.dp)

// La photo devant, les infos au dos : la carte pivote quand retournee change
// avecBandeau : affiche le nom ou la catégorie au-dessus de la photo
@Composable
fun GrandeCarte(
    vetement: Vetement,
    retournee: Boolean,
    avecBandeau: Boolean,
    onClic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Passe de 0 à 180 degrés en une demi-seconde
    val angle by animateFloatAsState(if (retournee) 180f else 0f, tween(DUREE_RETOURNEMENT))
    // À mi-chemin, la carte est vue par la tranche : c'est là qu'on change de face
    val dosVisible = angle > 90f

    Box(
        modifier
            .height(HAUTEUR_GRANDE_CARTE)
            .graphicsLayer {
                rotationY = angle
                // Éloigne le point de vue : sans ça, la carte se déforme trop en tournant
                cameraDistance = 12f * density
                // Une capsule : le haut et le bas sont tout ronds
                shape = CircleShape
                clip = true
                // L'ombre détache la carte du fond. Elle s'efface dès que la carte tourne, sinon elle se décale
                val inclinaison = minOf(angle, 180f - angle)
                val force = (1f - inclinaison / 20f).coerceIn(0f, 1f)
                shadowElevation = if (force > 0f) 8.dp.toPx() else 0f
                ambientShadowColor = Color.Black.copy(alpha = force)
                spotShadowColor = Color.Black.copy(alpha = force)
            }
            // Visible seulement si la photo est introuvable
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(
                interactionSource = null,
                // Pas de voile gris au toucher : la carte qui tourne suffit
                indication = null,
                // Lu par TalkBack
                onClickLabel = stringResource(if (retournee) R.string.voir_photo else R.string.voir_infos),
                role = Role.Button,
                onClick = onClic,
            ),
    ) {
        if (dosVisible) {
            // Retourné une deuxième fois, sinon le texte serait à l'envers comme dans un miroir
            Dos(vetement, Modifier.graphicsLayer { rotationY = 180f })
        } else if (avecBandeau) {
            ContenuCarte(
                vetement,
                MaterialTheme.typography.titleMedium,
                margesNom = PaddingValues(start = 52.dp, top = 32.dp, end = 52.dp, bottom = 12.dp),
            )
        } else {
            AsyncImage(
                model = vetement.photo,
                // Lu par TalkBack, puisque le nom n'est pas écrit
                contentDescription = vetement.nom ?: stringResource(vetement.categorie.libelle),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        if (!dosVisible) IndiceInfos(Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp))
    }
}

// Un « i » qui bat comme un cœur : il invite à toucher la carte pour voir les infos
@Composable
private fun IndiceInfos(modifier: Modifier) {
    val taille by rememberInfiniteTransition().animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            // keyframes : la taille à chaque instant, en millisecondes. Deux battements, puis une pause
            keyframes {
                durationMillis = 2000
                1f at 0
                1.25f at 150
                1f at 300
                1.25f at 450
                1f at 650
            },
        ),
    )

    Icon(
        painterResource(R.drawable.ic_infos),
        // Décoratif : TalkBack lit déjà « Voir les infos » sur la carte
        contentDescription = null,
        modifier = modifier
            .graphicsLayer {
                scaleX = taille
                scaleY = taille
            }
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .padding(8.dp)
            .size(20.dp),
        tint = MaterialTheme.colorScheme.onPrimary,
    )
}

// Une carte de la grille, agrandie par-dessus l'écran. Toucher à côté ou faire retour la referme
@Composable
fun CarteAgrandie(vetement: Vetement, onFermer: () -> Unit) {
    var retournee by rememberSaveable { mutableStateOf(false) }

    // Dialog : assombrit l'écran derrière. usePlatformDefaultWidth = false : on choisit la largeur
    Dialog(onFermer, DialogProperties(usePlatformDefaultWidth = false)) {
        // La carte grandit en apparaissant
        val taille = remember { Animatable(0.6f) }
        LaunchedEffect(Unit) { taille.animateTo(1f, tween(300)) }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onFermer() } },
            contentAlignment = Alignment.Center,
        ) {
            GrandeCarte(
                vetement = vetement,
                retournee = retournee,
                // Tout est déjà écrit au dos : la photo prend toute la carte
                avecBandeau = false,
                onClic = { retournee = !retournee },
                modifier = Modifier
                    .width(largeurGrandeCarte(maxWidth))
                    .graphicsLayer {
                        scaleX = taille.value
                        scaleY = taille.value
                    },
            )
        }
    }
}

// Les infos du vêtement, au milieu de la carte
@Composable
private fun Dos(vetement: Vetement, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            // Une ombre à l'intérieur du bord, égale partout : le dos a l'air creusé
            .innerShadow(
                CircleShape,
                Shadow(
                    radius = 24.dp,
                    color = MaterialTheme.colorScheme.primary,
                    alpha = 0.35f,
                ),
            )
            // Utile seulement si le téléphone affiche les textes en très grand
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        vetement.nom?.let { EtiquetteNom(it) }
        Titre(vetement)
        // Sans titres : les mots se comprennent seuls
        Pastilles(
            vetement.saisons.map { stringResource(it.libelle) } + listOfNotNull(
                // « Moyen » tout seul ne serait pas clair
                stringResource(
                    if (vetement.chaleur == Chaleur.MOYEN) R.string.chaleur_moyenne else vetement.chaleur.libelle,
                ),
                // Affiché seulement si le vêtement est imperméable
                if (vetement.impermeable) stringResource(R.string.impermeable) else null,
            ),
        )
    }
}

// Le nom dans un rectangle vert foncé, pour les vêtements qui en ont un
@Composable
private fun EtiquetteNom(nom: String) {
    Text(
        text = nom,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onPrimary,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.titleSmall,
    )
}

// La catégorie en gras, puis la couleur si elle est remplie
@Composable
private fun Titre(vetement: Vetement) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(vetement.categorie.libelle),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
        )
        vetement.couleur?.let { couleur ->
            Text(
                text = couleur,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

// Une rangée de pastilles, qui passe à la ligne si elle est trop longue
@Composable
private fun Pastilles(textes: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        textes.forEach { texte ->
            Text(
                text = texte,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
