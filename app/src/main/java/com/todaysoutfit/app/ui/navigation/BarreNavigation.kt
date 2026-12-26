package com.todaysoutfit.app.ui.navigation

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun BarreNavigation(routeActuelle: String?, onOngletChoisi: (Onglet) -> Unit) {
    Row(
        modifier = Modifier
            // Laisse la place à la barre de gestes d'Android
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Onglet.entries.forEach { onglet ->
            val choisi = onglet.route == routeActuelle
            OngletBarre(
                onglet = onglet,
                choisi = choisi,
                onClic = { onOngletChoisi(onglet) },
                // L'onglet choisi prend la place dont il a besoin, sans écraser les autres
                modifier = if (choisi) Modifier.weight(1f, fill = false) else Modifier,
            )
        }
    }
}

@Composable
private fun OngletBarre(onglet: Onglet, choisi: Boolean, onClic: () -> Unit, modifier: Modifier) {
    val titre = stringResource(onglet.titre)
    val couleur = if (choisi) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    val degrade = Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))

    Row(
        modifier = modifier
            .height(48.dp)
            .widthIn(min = 48.dp)
            .clip(CircleShape)
            .then(if (choisi) Modifier.background(degrade) else Modifier)
            .selectable(selected = choisi, role = Role.Tab, onClick = onClic)
            .animateContentSize()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(if (choisi) onglet.iconePleine else onglet.icone),
            // Lu par TalkBack quand le nom n'est pas affiché
            contentDescription = if (choisi) null else titre,
            tint = couleur,
        )
        if (choisi) {
            Text(
                text = titre,
                color = couleur,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
