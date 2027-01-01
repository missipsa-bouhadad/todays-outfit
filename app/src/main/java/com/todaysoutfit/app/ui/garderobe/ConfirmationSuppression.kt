package com.todaysoutfit.app.ui.garderobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
fun ConfirmationSuppression(titre: String, consequence: String, onConfirmer: () -> Unit, onAnnuler: () -> Unit) {
    Confirmation(
        icone = R.drawable.ic_supprimer,
        titre = titre,
        consequence = consequence,
        texteConfirmer = stringResource(R.string.supprimer),
        texteAnnuler = stringResource(R.string.annuler),
        onConfirmer = onConfirmer,
        onAnnuler = onAnnuler,
    )
}

// Une question avec deux boutons, avant une action qui fait perdre quelque chose
@Composable
fun Confirmation(
    icone: Int,
    titre: String,
    consequence: String,
    texteConfirmer: String,
    texteAnnuler: String,
    onConfirmer: () -> Unit,
    onAnnuler: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onAnnuler,
        confirmButton = {
            // Les deux boutons : annuler et confirmer
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = onAnnuler, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(texteAnnuler)
                }
                Button(onClick = onConfirmer, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(texteConfirmer)
                }
            }
        },
        icon = { IconeLumineuse(icone, MaterialTheme.colorScheme.primary) },
        title = {
            Text(
                text = titre,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = { Text(consequence, Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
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
