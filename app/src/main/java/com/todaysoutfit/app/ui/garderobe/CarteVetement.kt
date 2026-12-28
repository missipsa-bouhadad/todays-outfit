package com.todaysoutfit.app.ui.garderobe

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.Vetement

// Largeur ÷ hauteur d'une carte de la grille : la hauteur fait environ 1,4 fois la largeur
const val FORMAT_CARTE = 0.72f

// Un petit cintre au-dessus d'une carte de la grille
@Composable
fun SurCintre(carte: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        // Négatif : l'icône a un peu de vide en bas, la carte remonte pour toucher le cintre
        verticalArrangement = Arrangement.spacedBy((-8).dp),
    ) {
        Icon(
            painterResource(R.drawable.ic_garde_robe),
            // Décoratif
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = MaterialTheme.colorScheme.outline,
        )
        carte()
    }
}

// Le nom ou la catégorie en haut, un trait fin, puis la photo
@Composable
fun CarteVetement(vetement: Vetement, onClic: () -> Unit) {
    Box(
        Modifier
            .aspectRatio(FORMAT_CARTE)
            // L'ombre, et la découpe de la carte en capsule
            .shadow(2.dp, CircleShape)
            // Visible seulement si la photo est introuvable
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(role = Role.Button, onClick = onClic),
    ) {
        ContenuCarte(
            vetement = vetement,
            styleNom = MaterialTheme.typography.titleSmall,
            margesNom = PaddingValues(start = 22.dp, top = 28.dp, end = 22.dp, bottom = 8.dp),
        )
    }
}

// Le contenu d'une carte
@Composable
fun ContenuCarte(vetement: Vetement, styleNom: TextStyle, margesNom: PaddingValues) {
    Column {
        BandeauNom(vetement, styleNom, margesNom)
        AsyncImage(
            model = vetement.photo,
            // Le bandeau décrit déjà le vêtement
            contentDescription = null,
            // weight : la photo prend toute la hauteur qui reste
            // Du blanc derrière, visible si le fond de la photo a été retiré
            modifier = Modifier.weight(1f).fillMaxWidth().background(MaterialTheme.colorScheme.surface),
            contentScale = ContentScale.Crop,
        )
    }
}

// Le nom, ou la catégorie s'il n'y en a pas, et un trait fin. C'est la carte qui arrondit les coins du bandeau
@Composable
fun BandeauNom(vetement: Vetement, style: TextStyle, marges: PaddingValues) {
    Text(
        text = vetement.nom ?: stringResource(vetement.categorie.libelle),
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(marges),
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = style,
    )
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
}
