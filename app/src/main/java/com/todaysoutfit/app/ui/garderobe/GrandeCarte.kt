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
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
// Les espaces autour du nom sur la grande carte (devant et au dos)
private val MARGES_NOM = PaddingValues(start = 52.dp, top = 32.dp, end = 52.dp, bottom = 12.dp)

// Moins large que l'écran : dans le carrousel, on voit un bout des cartes voisines
fun largeurGrandeCarte(largeurEcran: Dp): Dp = (largeurEcran * 0.72f).coerceAtMost(320.dp)

// La photo devant, les infos au dos : la carte pivote quand retournee change
// Glisser la photo vers le haut montre les actions cachées dessous
// avecBandeau : affiche le nom ou la catégorie au-dessus de la photo
// active : false pour les cartes voisines du carrousel, qu'on ne peut pas glisser
@Composable
fun GrandeCarte(
    vetement: Vetement,
    retournee: Boolean,
    avecBandeau: Boolean,
    onClic: () -> Unit,
    onModifier: () -> Unit,
    onSupprimer: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = true,
) {
    // Passe de 0 à 180 degrés en une demi-seconde
    val angle by animateFloatAsState(if (retournee) 180f else 0f, tween(DUREE_RETOURNEMENT))
    // À mi-chemin, la carte est vue par la tranche : c'est là qu'on change de face
    val dosVisible = angle > 90f

    val scope = rememberCoroutineScope()
    val hauteurMax = with(LocalDensity.current) { HAUTEUR_ACTIONS.toPx() }
    // L'état de cette carte : de combien elle est remontée, et de quoi la faire bouger. Chaque carte a le sien
    val etatCarte = remember(vetement.id, hauteurMax) { EtatCarte(hauteurMax, scope) }
    // derivedStateOf : redessine seulement quand la réponse change, pas à chaque pixel du glissement
    val actionsVisibles by remember(etatCarte) { derivedStateOf { etatCarte.hauteur > 0f } }
    // lance son code à l'affichage de la carte, puis à chaque fois que active change (passer à une autre carte referme celle-ci)
    LaunchedEffect(active) { if (!active) etatCarte.changer(ouvrir = false) }

    Box(modifier.height(HAUTEUR_GRANDE_CARTE).glisserCarte(etatCarte, actif = active && !retournee)) {
        if (actionsVisibles) {
            ActionsCarte(
                // La carte redescend, puis elle tourne
                onInfos = { etatCarte.changer(ouvrir = false, ensuite = onClic) },
                onModifier = {
                    etatCarte.changer(ouvrir = false)
                    onModifier()
                },
                onSupprimer = onSupprimer,
            )
        }
        FacesCarte(
            vetement = vetement,
            angle = angle,
            dosVisible = dosVisible,
            avecBandeau = avecBandeau,
            etatCarte = etatCarte,
            // Toucher une carte remontée la redescend, au lieu de la retourner
            onClic = { if (etatCarte.ouverte) etatCarte.changer(ouvrir = false) else onClic() },
            onFleche = { if (active) etatCarte.changer(ouvrir = !etatCarte.ouverte) else onClic() },
        )
    }
}

// La photo ou les infos, selon l'angle de la carte
@Composable
private fun FacesCarte(
    vetement: Vetement,
    angle: Float,
    dosVisible: Boolean,
    avecBandeau: Boolean,
    etatCarte: EtatCarte,
    onClic: () -> Unit,
    onFleche: () -> Unit,
) {
    val description = vetement.nom ?: stringResource(vetement.categorie.libelle)

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = angle
                // Éloigne le point de vue : sans ça, la carte se déforme trop en tournant
                cameraDistance = 12f * density
                // Une capsule : le haut et le bas sont tout ronds. Son bas remonte quand on glisse
                shape = CapsuleRaccourcie(etatCarte.hauteur)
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
                onClickLabel = stringResource(if (dosVisible) R.string.voir_photo else R.string.voir_infos),
                role = Role.Button,
                onClick = onClic,
            )
            // Lu par TalkBack quand le nom n'est pas écrit. Sur la photo, cela lui cacherait les actions
            .semantics { if (!avecBandeau && !dosVisible) contentDescription = description },
    ) {
        if (dosVisible) {
            // Retourné une deuxième fois, sinon le texte serait à l'envers comme dans un miroir
            Dos(vetement, onRetourner = onClic, Modifier.graphicsLayer { rotationY = 180f })
        } else if (avecBandeau) {
            ContenuCarte(
                vetement,
                MaterialTheme.typography.titleMedium,
                margesNom = MARGES_NOM,
            )
        } else {
            AsyncImage(
                model = vetement.photo,
                // La carte décrit déjà le vêtement
                contentDescription = null,
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                contentScale = ContentScale.Crop,
            )
        }
        if (!dosVisible) {
            FlecheActions(etatCarte, onFleche, Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp))
        }
    }
}

// Une flèche qui bat comme un cœur : elle invite à glisser la carte vers le haut. La toucher marche aussi
@Composable
private fun FlecheActions(etatCarte: EtatCarte, onClic: () -> Unit, modifier: Modifier) {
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
        painterResource(R.drawable.ic_fleche_haut),
        contentDescription = stringResource(if (etatCarte.ouverte) R.string.cacher_actions else R.string.voir_actions),
        modifier = modifier
            // Une zone de 48 dp, plus facile à toucher que la flèche seule
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = taille
                scaleY = taille
                // Suit le bas de la carte, et pointe vers le bas une fois la carte remontée
                translationY = -etatCarte.hauteur
                rotationZ = 180f * etatCarte.fraction
            }
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable(role = Role.Button, onClick = onClic)
            .padding(6.dp)
            .size(24.dp),
        tint = MaterialTheme.colorScheme.onPrimary,
    )
}

// Une carte de la grille, agrandie par-dessus l'écran. Toucher à côté ou faire retour la referme
@Composable
fun CarteAgrandie(
    vetement: Vetement,
    onFermer: () -> Unit,
    onModifier: () -> Unit,
    onSupprimer: () -> Unit,
) {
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
                onModifier = onModifier,
                onSupprimer = onSupprimer,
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

// Le même bandeau que sur la photo, les infos au milieu, le bouton pour revenir à la photo en bas
@Composable
private fun Dos(vetement: Vetement, onRetourner: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BandeauNom(vetement, MaterialTheme.typography.titleMedium, MARGES_NOM)
        Infos(vetement, Modifier.weight(1f))
        FilledTonalIconButton(onClick = onRetourner, modifier = Modifier.padding(bottom = 14.dp)) {
            Icon(painterResource(R.drawable.ic_retourner), stringResource(R.string.voir_photo))
        }
    }
}

@Composable
private fun Infos(vetement: Vetement, modifier: Modifier) {
    Column(
        modifier = modifier
            // Utile seulement si le téléphone affiche les textes en très grand
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        if (vetement.nom != null || vetement.couleur != null) Titre(vetement)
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

// La catégorie en gras, puis la couleur si elle est remplie
@Composable
private fun Titre(vetement: Vetement) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Sans nom, la catégorie est déjà dans le bandeau
        if (vetement.nom != null) {
            Text(
                text = stringResource(vetement.categorie.libelle),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
            )
        }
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
