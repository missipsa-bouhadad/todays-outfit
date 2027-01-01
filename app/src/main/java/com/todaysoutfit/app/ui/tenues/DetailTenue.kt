package com.todaysoutfit.app.ui.tenues

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.TenueComplete
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.local.estSansFond
import com.todaysoutfit.app.ui.garderobe.TexteErreur
import com.todaysoutfit.app.ui.garderobe.libelle
import kotlinx.coroutines.launch

private const val VETEMENTS_PAR_LIGNE = 3

// La tenue agrandie sur tout l'écran, avec son nom et ses vêtements en dessous
@Composable
fun DetailTenue(
    tenue: TenueComplete,
    echec: Boolean, // le nouveau nom ou la suppression n'a pas été enregistré
    onRenommer: (String) -> Unit,
    onModifier: () -> Unit,
    onSupprimer: () -> Unit,
    onFermer: () -> Unit,
) {
    // 0 : fermé, 1 : ouvert. Fait apparaître la page et grandir la tenue
    val ouverture = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { ouverture.animateTo(1f, tween(300)) }

    fun fermer() {
        scope.launch {
            ouverture.animateTo(0f, tween(200))
            onFermer()
        }
    }

    // decorFitsSystemWindows = false : prend tout l'écran, barres du téléphone comprises
    Dialog(::fermer, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val fond = Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceContainer),
        )
        Surface(
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = ouverture.value }.background(fond),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            BoxWithConstraints {
                val hauteurMax = maxHeight * 0.6f
                Column {
                    // Le fond vert derrière l'heure et la batterie
                    Spacer(
                        Modifier
                            .fillMaxWidth()
                            .windowInsetsTopHeight(WindowInsets.statusBars)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Box(Modifier.weight(1f)) {
                        TenueAffichee(
                            tenue = tenue,
                            modifier = Modifier
                                .fillMaxSize()
                                // En haut : la place des boutons, pour qu'ils ne cachent pas la tenue
                                .padding(start = 24.dp, top = 80.dp, end = 24.dp, bottom = 24.dp)
                                .graphicsLayer {
                                    scaleX = 0.6f + 0.4f * ouverture.value
                                    scaleY = scaleX
                                },
                        )
                        MenuOptions(onModifier, onSupprimer, Modifier.align(Alignment.TopStart).padding(16.dp))
                        BoutonFleche(
                            description = stringResource(R.string.fermer),
                            onClic = ::fermer,
                            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                            versInterieur = true,
                        )
                    }
                    Details(tenue, echec, onRenommer, Modifier.heightIn(max = hauteurMax))
                }
            }
        }
    }
}

// Les trois barres, qui ouvrent un menu pour modifier ou supprimer la tenue
@Composable
private fun MenuOptions(onModifier: () -> Unit, onSupprimer: () -> Unit, modifier: Modifier) {
    var ouvert by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        BoutonIcone(R.drawable.ic_options, stringResource(R.string.options_tenue), onClic = { ouvert = true })
        DropdownMenu(
            expanded = ouvert,
            onDismissRequest = { ouvert = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Option(R.drawable.ic_modifier, stringResource(R.string.modifier)) {
                ouvert = false
                onModifier()
            }
            Option(R.drawable.ic_supprimer, stringResource(R.string.supprimer)) {
                ouvert = false
                onSupprimer()
            }
        }
    }
}

@Composable
private fun Option(icone: Int, texte: String, onClic: () -> Unit) {
    DropdownMenuItem(
        text = { Text(texte) },
        onClick = onClic,
        leadingIcon = { Icon(painterResource(icone), contentDescription = null) },
    )
}

// Le nom et les vêtements
@Composable
private fun Details(tenue: TenueComplete, echec: Boolean, onRenommer: (String) -> Unit, modifier: Modifier) {
    val vetements = tenue.vetements.map { it.vetement }.sortedBy { it.categorie }

    // safeDrawing : laisse la place au clavier et à la barre du téléphone
    Column(modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))) {
        Column(Modifier.padding(horizontal = 24.dp)) {
            NomModifiable(tenue.tenue.nom, onRenommer)
            if (echec) TexteErreur(stringResource(R.string.erreur_enregistrement_tenue))
            Text(
                text = vetements.map { nomDe(it) }.joinToString(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        // Seuls les vêtements défilent : le nom reste visible
        Column(
            Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 16.dp, end = 24.dp, bottom = 24.dp),
        ) {
            GrilleVetements(vetements)
        }
    }
}

// Le nom, avec un crayon pour l'écrire directement à sa place
@Composable
private fun NomModifiable(nom: String, onRenommer: (String) -> Unit) {
    var enModification by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (enModification) {
            var saisie by rememberSaveable { mutableStateOf(nom) }
            val focus = remember { FocusRequester() }
            LaunchedEffect(Unit) { focus.requestFocus() }
            // Le retour annule la modification
            BackHandler { enModification = false }

            fun valider() {
                onRenommer(saisie)
                enModification = false
            }

            // Le même champ que pour nommer une nouvelle tenue, sans son icône
            ChampNom(
                nom = saisie,
                onChanger = { saisie = it.take(NOM_MAX) },
                onValider = ::valider,
                focus = focus,
                modifier = Modifier.weight(1f),
                toucheClavier = ImeAction.Done,
                avecIcone = false,
            )
            IconButton(onClick = ::valider, enabled = saisie.isNotBlank()) {
                Icon(painterResource(R.drawable.ic_valider), stringResource(R.string.valider))
            }
        } else {
            // fill = false : le crayon reste juste après le nom
            Text(
                text = nom,
                modifier = Modifier.weight(1f, fill = false),
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge,
            )
            // Le même crayon que pour les vêtements
            FilledTonalIconButton(onClick = { enModification = true }, Modifier.padding(start = 8.dp)) {
                Icon(painterResource(R.drawable.ic_modifier), stringResource(R.string.modifier_nom))
            }
        }
    }
}

// Les vêtements côte à côte sur un fond blanc
@Composable
private fun GrilleVetements(vetements: List<Vetement>) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            for (ligne in vetements.chunked(VETEMENTS_PAR_LIGNE)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (vetement in ligne) PhotoVetement(vetement, Modifier.weight(1f))
                    // Les cases vides de la dernière ligne, pour garder la même taille partout
                    repeat(VETEMENTS_PAR_LIGNE - ligne.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun PhotoVetement(vetement: Vetement, modifier: Modifier) {
    AsyncImage(
        model = photoRognee(vetement.photo),
        contentDescription = nomDe(vetement),
        modifier = modifier.fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(12.dp)),
        // Sans fond, on montre le vêtement en entier
        contentScale = if (estSansFond(vetement.photo)) ContentScale.Fit else ContentScale.Crop,
    )
}

// Le nom est facultatif : sinon, la catégorie
@Composable
private fun nomDe(vetement: Vetement): String = vetement.nom ?: stringResource(vetement.categorie.libelle)
