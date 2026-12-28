package com.todaysoutfit.app.ui.garderobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.R

// Demande une confirmation avant de supprimer
@Composable
fun ConfirmationSuppression(onConfirmer: () -> Unit, onAnnuler: () -> Unit) {
    AlertDialog(
        onDismissRequest = onAnnuler,
        confirmButton = {
            // Les deux boutons : annuler et supprimer
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = onAnnuler, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.annuler))
                }
                Button(onClick = onConfirmer, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.supprimer))
                }
            }
        },
        icon = { IconeLumineuse(R.drawable.ic_supprimer, MaterialTheme.colorScheme.primary) },
        title = {
            Text(
                text = stringResource(R.string.confirmer_suppression),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = { Text(stringResource(R.string.consequence_suppression), textAlign = TextAlign.Center) },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}

// Une icône dans un rond, avec un halo vert tout autour
@Composable
fun IconeLumineuse(icone: Int, couleur: Color) {
    Icon(
        painterResource(icone),
        contentDescription = null,
        modifier = Modifier
            .padding(8.dp)
            .dropShadow(
                CircleShape,
                Shadow(radius = 24.dp, spread = 4.dp, color = MaterialTheme.colorScheme.primary, alpha = 0.4f),
            )
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            .padding(14.dp)
            .size(28.dp),
        tint = couleur,
    )
}
