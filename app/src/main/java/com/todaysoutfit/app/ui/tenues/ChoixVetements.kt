package com.todaysoutfit.app.ui.tenues

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.todaysoutfit.app.R
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.local.estSansFond
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.ui.garderobe.libelle

// La garde-robe dans un menu qui monte du bas. Toucher un vêtement l'ajoute à la tenue ou le retire
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuVetements(
    vetements: List<Vetement>,
    dansLaTenue: Set<Long>,
    onBasculer: (Vetement) -> Unit,
    onFermer: () -> Unit,
) {
    // null : toutes les catégories
    var categorie by rememberSaveable { mutableStateOf<Categorie?>(null) }
    val complet = dansLaTenue.size >= VETEMENTS_MAX

    ModalBottomSheet(onDismissRequest = onFermer) {
        Text(
            stringResource(R.string.choisir_vetements),
            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
        )
        if (complet) {
            Text(
                stringResource(R.string.vetements_max, VETEMENTS_MAX),
                Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        LigneCategories(
            // Seulement les catégories où il y a des vêtements
            categories = Categorie.entries.filter { c -> vetements.any { it.categorie == c } },
            choisie = categorie,
            // Toucher la catégorie choisie montre de nouveau tous les vêtements
            onChoisir = { categorie = if (it == categorie) null else it },
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(96.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(vetements.filter { categorie == null || it.categorie == categorie }, key = { it.id }) { vetement ->
                val coche = vetement.id in dansLaTenue
                // Une fois au maximum, on peut encore retirer
                CarteVetementACocher(vetement, coche, actif = coche || !complet, onCocher = { onBasculer(vetement) })
            }
        }
    }
}

// Les catégories sur une ligne qui défile
@Composable
private fun LigneCategories(categories: List<Categorie>, choisie: Categorie?, onChoisir: (Categorie) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categories) { categorie ->
            FilterChip(
                selected = categorie == choisie,
                onClick = { onChoisir(categorie) },
                label = { Text(stringResource(categorie.libelle)) },
            )
        }
    }
}

@Composable
private fun CarteVetementACocher(vetement: Vetement, coche: Boolean, actif: Boolean, onCocher: () -> Unit) {
    val forme = RoundedCornerShape(16.dp)
    val couleurs = MaterialTheme.colorScheme
    Box(
        Modifier
            .aspectRatio(0.8f)
            .alpha(if (actif) 1f else 0.4f)
            .clip(forme)
            .background(couleurs.surface)
            .toggleable(value = coche, enabled = actif, role = Role.Checkbox, onValueChange = { onCocher() }),
    ) {
        PhotoCarte(vetement)
        if (coche) {
            Box(Modifier.fillMaxSize().border(2.dp, couleurs.primary, forme))
            Icon(
                painterResource(R.drawable.ic_cercle_coche),
                // toggleable annonce déjà si la carte est cochée
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(couleurs.surface, CircleShape)
                    .size(20.dp),
                tint = couleurs.primary,
            )
        }
    }
}

// La photo d'un vêtement, qui remplit sa carte
@Composable
fun PhotoCarte(vetement: Vetement) {
    val sansFond = estSansFond(vetement.photo)
    AsyncImage(
        model = photoRognee(vetement.photo),
        contentDescription = vetement.nom ?: stringResource(vetement.categorie.libelle),
        modifier = Modifier.fillMaxSize().padding(if (sansFond) 10.dp else 0.dp),
        // Sans fond, on montre le vêtement en entier
        contentScale = if (sansFond) ContentScale.Fit else ContentScale.Crop,
    )
}
