package com.todaysoutfit.app.ui.garderobe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R

// Au moment d'enregistrer, rappelle qu'on peut retirer le fond de la photo
@Composable
fun RappelRetraitFond(
    onRetirerFond: () -> Unit,
    onEnregistrer: () -> Unit,
    onFermer: () -> Unit, // retour, ou toucher à côté : on revient au formulaire
) {
    AlertDialog(
        onDismissRequest = onFermer,
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRetirerFond, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.retirer_fond))
                }
                FilledTonalButton(onClick = onEnregistrer, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.enregistrer_ainsi))
                }
            }
        },
        // Unspecified : garde les couleurs de la baguette
        icon = { IconeLumineuse(R.drawable.ic_baguette_magique, Color.Unspecified) },
        title = {
            Text(
                text = stringResource(R.string.rappel_fond),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = { Text(stringResource(R.string.rappel_fond_explication), textAlign = TextAlign.Center) },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}
