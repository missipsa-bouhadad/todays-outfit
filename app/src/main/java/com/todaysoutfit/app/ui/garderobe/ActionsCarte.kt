package com.todaysoutfit.app.ui.garderobe

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Les boutons infos, modifier et supprimer, cachés sous la grande carte, et le geste qui les montre (glisser la carte vers le haut)

// De combien le bas de la carte remonte pour montrer les boutons
val HAUTEUR_ACTIONS = 96.dp

// Retient où en est la carte et la fait bouger
class EtatCarte(private val hauteurMax: Float, private val scope: CoroutineScope) {
    // En pixels : 0 quand la carte est en bas, hauteurMax quand elle est remontée
    var hauteur by mutableFloatStateOf(0f)
        private set
    var ouverte by mutableStateOf(false)
        private set
    private var animation: Job? = null

    // De 0 (en bas) à 1 (remontée)
    val fraction get() = hauteur / hauteurMax

    // Déplace la carte quand le doigt glisse, vers le haut (distance négative) ou vers le bas (distance positive)
    fun deplacer(distance: Float) {
        animation?.cancel()
        hauteur = (hauteur - distance).coerceIn(0f, hauteurMax)
    }

    // Déplace aussi la carte, mais jusqu'au bout, quand on clic sur la flèche ou quand on lâche le doigt
    // ensuite : ce qu'on fait une fois le mouvement fini (retourner la carte, pour le bouton infos)
    fun changer(ouvrir: Boolean, ensuite: () -> Unit = {}) {
        ouverte = ouvrir
        animation?.cancel()
        animation = scope.launch {
            animate(hauteur, if (ouvrir) hauteurMax else 0f, animationSpec = tween(250)) { valeur, _ -> hauteur = valeur }
            ensuite()
        }
    }
}

// Glisser vers le haut ouvre, vers le bas ferme. Les autres glissements font défiler l'écran
fun Modifier.glisserCarte(etatCarte: EtatCarte, actif: Boolean) = pointerInput(etatCarte, actif) {
    if (!actif) return@pointerInput
    awaitEachGesture {
        val doigt = awaitFirstDown(requireUnconsumed = false)
        val etaitOuverte = etatCarte.ouverte
        val glissement = awaitVerticalTouchSlopOrCancellation(doigt.id) { mouvement, distance ->
            val versLeHaut = distance < 0
            // consume : c'est la carte qui bouge, pas l'écran
            if (versLeHaut != etaitOuverte) mouvement.consume()
        }
        if (glissement != null) {
            verticalDrag(glissement.id) {
                etatCarte.deplacer(it.positionChange().y)
                it.consume()
            }
            // Un quart du chemin suffit. Sinon, la carte revient à sa place
            etatCarte.changer(ouvrir = etatCarte.fraction > if (etaitOuverte) 0.75f else 0.25f)
        }
    }
}

// Une capsule dont le bas est remonté de quelques pixels
data class CapsuleRaccourcie(private val enMoins: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        CircleShape.createOutline(size.copy(height = size.height - enMoins), layoutDirection, density)
}

// Une capsule blanche, avec les trois actions en bas
@Composable
fun ActionsCarte(onInfos: () -> Unit, onModifier: () -> Unit, onSupprimer: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(8.dp, CircleShape)
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            modifier = Modifier.padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            // Les actions de la carte
            Action(R.drawable.ic_infos, stringResource(R.string.voir_infos), onInfos, Modifier.padding(bottom = 14.dp))
            Action(R.drawable.ic_modifier, stringResource(R.string.modifier), onModifier)
            Action(R.drawable.ic_supprimer, stringResource(R.string.supprimer), onSupprimer, Modifier.padding(bottom = 14.dp))
        }
    }
}

@Composable
private fun Action(icone: Int, description: String, onClic: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalIconButton(onClick = onClic, modifier = modifier) {
        Icon(painterResource(icone), contentDescription = description)
    }
}
