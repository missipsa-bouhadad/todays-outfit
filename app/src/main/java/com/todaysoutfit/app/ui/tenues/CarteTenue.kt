package com.todaysoutfit.app.ui.tenues

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.data.local.TenueComplete

private val FORME_CARTE = RoundedCornerShape(24.dp)

// La tenue sur une carte blanche, avec son nom en bas
@Composable
fun CarteTenue(
    tenue: TenueComplete,
    onClic: () -> Unit,
    modifier: Modifier, // donne la taille de la carte
) {
    val couleurs = MaterialTheme.colorScheme
    Surface(
        onClick = onClic,
        modifier = modifier,
        shape = FORME_CARTE,
        color = couleurs.surface,
        shadowElevation = 4.dp,
    ) {
        Column {
            TenueAffichee(tenue, Modifier.weight(1f).fillMaxWidth().padding(8.dp).clearAndSetSemantics { })
            Text(
                text = tenue.tenue.nom,
                // Le bas du fond est arrondi par la forme de la carte
                modifier = Modifier
                    .fillMaxWidth()
                    .background(couleurs.primary)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                color = couleurs.onPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}
