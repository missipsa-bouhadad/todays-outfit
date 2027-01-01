package com.todaysoutfit.app.ui.tenues

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.estSansFond
import com.todaysoutfit.app.ui.garderobe.Message
import com.todaysoutfit.app.ui.garderobe.libelle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// L'espace où on pose les vêtements et où on les déplace librement
@Composable
fun EspaceTenue(
    vetementsPoses: List<VetementPose>,
    selection: Long?,
    onSelectionner: (Long) -> Unit,
    onDeselectionner: () -> Unit,
    onDeplacer: (id: Long, dx: Float, dy: Float) -> Unit,
    onTransformer: (id: Long, facteur: Float, angle: Float) -> Unit,
    onRetirer: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Le geste continue pendant que ces valeurs changent : rememberUpdatedState lui donne toujours la dernière
    val selectionActuelle by rememberUpdatedState(selection)
    val deplacer by rememberUpdatedState(onDeplacer)
    val transformer by rememberUpdatedState(onTransformer)

    // BoxWithConstraints : donne la taille de l'espace, pour y placer les vêtements
    BoxWithConstraints(
        modifier
            // Un vêtement qui dépasse est coupé au bord
            .clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            // Toucher le vide enlève la sélection
            .pointerInput(Unit) { detectTapGestures { onDeselectionner() } }
            // Deux doigts, n'importe où dans l'espace : agrandit, tourne et déplace le vêtement sélectionné
            .pointerInput(Unit) {
                awaitEachGesture {
                    do {
                        // Initial : l'espace reçoit le geste avant les vêtements
                        val evenement = awaitPointerEvent(PointerEventPass.Initial)
                        if (evenement.changes.count { it.pressed } >= 2) {
                            selectionActuelle?.let { id ->
                                transformer(id, evenement.calculateZoom(), evenement.calculateRotation())
                                val deplacement = evenement.calculatePan()
                                deplacer(id, deplacement.x / size.width, deplacement.y / size.width)
                            }
                            // consume : les vêtements ignorent ce geste
                            evenement.changes.forEach { it.consume() }
                        }
                    } while (evenement.changes.any { it.pressed })
                }
            },
    ) {
        val espace = DpSize(maxWidth, maxHeight)
        if (vetementsPoses.isEmpty()) {
            Box(Modifier.align(Alignment.Center)) { Message(stringResource(R.string.espace_vide)) }
        }
        for (vetementPose in vetementsPoses) {
            val id = vetementPose.vetement.id
            // key : Compose suit chaque vêtement par son id, même quand il passe devant les autres
            key(id) {
                VetementDeplacable(
                    vetementPose = vetementPose,
                    espace = espace,
                    selectionnee = id == selection,
                    onSelectionner = { onSelectionner(id) },
                    onDeplacer = { dx, dy -> onDeplacer(id, dx, dy) },
                    onRetirer = { onRetirer(id) },
                )
            }
        }
    }
}

// Un vêtement qu'on peut sélectionner et déplacer. Sélectionné, il a un cadre et une croix pour le retirer
@Composable
private fun VetementDeplacable(
    vetementPose: VetementPose,
    espace: DpSize,
    selectionnee: Boolean,
    onSelectionner: () -> Unit,
    onDeplacer: (dx: Float, dy: Float) -> Unit,
    onRetirer: () -> Unit,
) {
    // Les gestes continuent pendant que ces valeurs changent : rememberUpdatedState leur donne toujours la dernière
    val rotation by rememberUpdatedState(vetementPose.rotation)
    val espaceActuel by rememberUpdatedState(espace)
    val deplacer by rememberUpdatedState(onDeplacer)
    val selectionner by rememberUpdatedState(onSelectionner)
    // Partagé avec la photo, pour placer la croix au coin du cadre
    val format = remember { mutableFloatStateOf(1f) }

    PhotoVetementPose(
        vetementPose = vetementPose,
        largeur = espace.width,
        modifier = Modifier
            // Sélectionné dès que le doigt se pose, pour pouvoir pincer tout de suite
            .pointerInput(Unit) {
                awaitEachGesture {
                    // Initial : avant clickable, qui garderait le toucher pour lui
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    selectionner()
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { evenement, geste ->
                    evenement.consume()
                    // Le geste est mesuré dans le sens du vêtement : on le remet dans le sens de l'écran
                    val deplacement = geste.tourner(rotation)
                    deplacer(
                        deplacement.x / espaceActuel.width.toPx(),
                        deplacement.y / espaceActuel.width.toPx(),
                    )
                }
            }
            // indication = null : pas d'effet gris au toucher, le cadre suffit
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onSelectionner)
            .then(
                if (selectionnee) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                },
            ),
        format = format,
    )
    if (selectionnee) {
        val taille = tailleAffichee(vetementPose, espace.width, format.floatValue)
        // Le coin en haut à droite du cadre, qui tourne avec le vêtement
        val coin = Offset(taille.width.value / 2, -taille.height.value / 2).tourner(vetementPose.rotation)
        val demi = TAILLE_TOUCHER / 2
        CroixRetirer(
            onRetirer,
            Modifier.offset(
                // coerceIn : la croix reste dans l'espace, même si le coin en sort
                x = (espace.width * vetementPose.x + coin.x.dp).coerceIn(demi, espace.width - demi) - demi,
                y = (espace.width * vetementPose.y + coin.y.dp).coerceIn(demi, espace.height - demi) - demi,
            ),
        )
    }
}

// La place d'un bouton pour le doigt, plus grande que son dessin
private val TAILLE_TOUCHER = 48.dp

// La croix verte qui retire un vêtement de la tenue
@Composable
fun CroixRetirer(onClic: () -> Unit, modifier: Modifier) {
    Box(
        modifier.size(TAILLE_TOUCHER).clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClic),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_fermer),
            stringResource(R.string.retirer_de_la_tenue),
            Modifier.background(MaterialTheme.colorScheme.primary, CircleShape).padding(5.dp).size(14.dp),
            tint = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

// La photo d'un vêtement, à sa place dans l'espace
@Composable
fun PhotoVetementPose(
    vetementPose: VetementPose,
    largeur: Dp, // celle de l'espace
    modifier: Modifier = Modifier,
    // Largeur / hauteur de la photo, connue une fois la photo chargée
    format: MutableFloatState = remember { mutableFloatStateOf(1f) },
) {
    val taille = tailleAffichee(vetementPose, largeur, format.floatValue)

    AsyncImage(
        model = photoRognee(vetementPose.vetement.photo),
        contentDescription = vetementPose.vetement.nom ?: stringResource(vetementPose.vetement.categorie.libelle),
        onSuccess = { format.floatValue = it.result.image.width.toFloat() / it.result.image.height },
        modifier = Modifier
            // x et y donnent le centre, offset place le coin en haut à gauche
            .offset(largeur * vetementPose.x - taille.width / 2, largeur * vetementPose.y - taille.height / 2)
            .size(taille)
            .rotate(vetementPose.rotation)
            .then(modifier)
            // Coins arrondis seulement si la photo a encore son fond
            .then(if (estSansFond(vetementPose.vetement.photo)) Modifier else Modifier.clip(RoundedCornerShape(8.dp))),
        contentScale = ContentScale.Fit,
    )
}

// format : largeur / hauteur de la photo
private fun tailleAffichee(vetementPose: VetementPose, largeur: Dp, format: Float): DpSize {
    val grandCote = largeur * vetementPose.taille
    return if (format > 1f) DpSize(grandCote, grandCote / format) else DpSize(grandCote * format, grandCote)
}

private fun Offset.tourner(degres: Float): Offset {
    val angle = degres * PI.toFloat() / 180
    return Offset(x * cos(angle) - y * sin(angle), x * sin(angle) + y * cos(angle))
}
