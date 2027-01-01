package com.todaysoutfit.app.ui.tenues

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldDefaults.indicatorLine
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R
import com.todaysoutfit.app.ui.garderobe.IconeChamp
import com.todaysoutfit.app.ui.theme.MARGE_HAUT

// La première étape : donner un nom à la tenue, avant de choisir les vêtements
@Composable
fun EtapeNom(nom: String, onChangerNom: (String) -> Unit, onSuivant: () -> Unit) {
    // Le clavier s'ouvre tout de suite
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, top = MARGE_HAUT, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.nommer_tenue),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.nommer_tenue_explication),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        ChampNom(nom, onChangerNom, onSuivant, focus, Modifier.padding(top = 8.dp))
        Text(
            text = "${nom.length}/$NOM_MAX",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        Button(
            onClick = onSuivant,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 48.dp),
            enabled = nom.isNotBlank(),
        ) {
            Text(stringResource(R.string.suivant))
        }
    }
}

// Le même champ que la recherche : fond gris, icône à gauche et trait en bas
@Composable
fun ChampNom(
    nom: String,
    onChanger: (String) -> Unit,
    onValider: () -> Unit, // la touche du clavier
    focus: FocusRequester,
    modifier: Modifier = Modifier,
    toucheClavier: ImeAction = ImeAction.Next,
    avecIcone: Boolean = true,
) {
    // L'icône et le trait « s'allument » dès qu'il y a un nom
    val rempli = nom.isNotBlank()
    val trait by animateColorAsState(
        if (rempli) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    // Le curseur commence à la fin du nom
    var champ by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(nom, TextRange(nom.length)))
    }
    // Partagé avec le trait, qui est plus épais quand on écrit
    val interactions = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier,
        shape = TextFieldDefaults.shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        // IntrinsicSize.Min : la ligne prend la hauteur du champ, et l'icône peut la remplir
        Row(
            Modifier.height(IntrinsicSize.Min).indicatorLine(
                enabled = true,
                isError = false,
                interactionSource = interactions,
                colors = TextFieldDefaults.colors(focusedIndicatorColor = trait, unfocusedIndicatorColor = trait),
            ),
        ) {
            if (avecIcone) IconeChamp(R.drawable.ic_tenues, rempli, onClic = { focus.requestFocus() })
            TextField(
                // nom peut être plus court que ce qu'on a écrit : il a une longueur maximale
                value = champ.copy(text = nom),
                onValueChange = {
                    champ = it
                    onChanger(it.text)
                },
                modifier = Modifier.weight(1f).focusRequester(focus),
                interactionSource = interactions,
                placeholder = { Text(stringResource(R.string.nom_tenue)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = toucheClavier,
                ),
                // La touche du clavier fait comme le bouton
                keyboardActions = KeyboardActions { if (rempli) onValider() },
                // Ni fond ni trait : c'est le conteneur qu'on voit
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
        }
    }
}
