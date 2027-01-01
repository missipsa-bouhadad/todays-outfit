package com.todaysoutfit.app.ui.garderobe

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldDefaults.indicatorLine
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R

// La recherche à gauche et les filtres à droite, dans le même conteneur
@Composable
fun BarreRecherche(recherche: String, onRechercher: (String) -> Unit, nombreFiltres: Int, onFiltrer: () -> Unit) {
    // Sert à fermer le clavier
    val focus = LocalFocusManager.current
    // Sait si on est en train d'écrire dans la recherche : la barre « s'allume »
    val interactions = remember { MutableInteractionSource() }
    val active by interactions.collectIsFocusedAsState()
    val demandeFocus = remember { FocusRequester() }

    // Surface : un conteneur avec un fond et une forme (la barre de recherche)
    Surface(
        shape = TextFieldDefaults.shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        // IntrinsicSize.Min : la ligne prend la hauteur du champ, et la loupe peut la remplir
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                // Le trait du bas des champs, sur toute la barre : plus épais et vert foncé quand elle est active
                .indicatorLine(
                    enabled = true,
                    isError = false,
                    interactionSource = interactions,
                    colors = TextFieldDefaults.colors(),
                )
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconeChamp(R.drawable.ic_recherche, active, onClic = { demandeFocus.requestFocus() })
            TextField(
                value = recherche,
                onValueChange = onRechercher,
                modifier = Modifier.weight(1f).focusRequester(demandeFocus),
                interactionSource = interactions,
                placeholder = { Text(stringResource(R.string.rechercher), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingIcon = {
                    if (recherche.isNotEmpty()) {
                        IconButton(onClick = { onRechercher("") }) {
                            Icon(painterResource(R.drawable.ic_fermer), stringResource(R.string.effacer_recherche))
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                // Ni fond ni trait : c'est le conteneur qu'on voit
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
            VerticalDivider(Modifier.height(24.dp), color = MaterialTheme.colorScheme.outline)
            BoutonFiltres(nombreFiltres) {
                focus.clearFocus()
                onFiltrer()
            }
        }
    }
}

// Le bout gauche d'un champ : icône blanche sur fond vert foncé quand le champ est actif
@Composable
fun IconeChamp(@DrawableRes icone: Int, active: Boolean, onClic: () -> Unit) {
    // animateColorAsState : passe d'une couleur à l'autre en douceur
    val fond by animateColorAsState(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest)
    val couleur by animateColorAsState(
        if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(56.dp)
            .background(fond)
            // Toucher l'icône ouvre aussi le champ (sans créer un deuxième bouton pour TalkBack)
            .pointerInput(Unit) { detectTapGestures { onClic() } },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icone), contentDescription = null, tint = couleur)
    }
}

// Ouvre le menu des filtres. Une pastille indique combien sont actifs
@Composable
private fun BoutonFiltres(nombre: Int, onClic: () -> Unit) {
    val description =
        if (nombre == 0) stringResource(R.string.filtres) else stringResource(R.string.filtres_actifs, nombre)

    IconButton(onClick = onClic) {
        BadgedBox(
            badge = {
                if (nombre > 0) {
                    Badge(
                        // TalkBack lit déjà le nombre dans la description de l'icône
                        modifier = Modifier.clearAndSetSemantics {},
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) { Text("$nombre") }
                }
            },
        ) {
            Icon(painterResource(R.drawable.ic_filtre), description, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
