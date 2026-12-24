package com.todaysoutfit.app.ui.navigation

import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BarreNavigation(routeActuelle: String?, onOngletChoisi: (Onglet) -> Unit) {
    val couleurTrait = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    NavigationBar {
        Onglet.entries.forEach { onglet ->
            val choisi = onglet.route == routeActuelle
            NavigationBarItem(
                selected = choisi,
                onClick = { onOngletChoisi(onglet) },
                // Un trait après chaque onglet, sauf le dernier
                modifier = if (onglet == Onglet.entries.last()) Modifier else Modifier.traitADroite(couleurTrait),
                // Pas de description : le texte sous l'icône est déjà lu par TalkBack
                icon = { Icon(painterResource(onglet.icone), contentDescription = null) },
                label = {
                    Text(
                        text = stringResource(onglet.titre),
                        // Sur un petit téléphone, le texte en gras peut dépasser un peu au lieu d'être coupé
                        modifier = Modifier.wrapContentWidth(unbounded = true),
                        fontSize = if (choisi) 13.sp else 12.sp,
                        fontWeight = if (choisi) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
                },
            )
        }
    }
}

// Le trait qui sépare deux onglets
private fun Modifier.traitADroite(couleur: Color) = drawBehind {
    val x = size.width + 4.dp.toPx()
    val demiHauteur = 16.dp.toPx()
    drawLine(
        color = couleur,
        start = Offset(x, center.y - demiHauteur),
        end = Offset(x, center.y + demiHauteur),
        strokeWidth = 1.dp.toPx(),
    )
}
