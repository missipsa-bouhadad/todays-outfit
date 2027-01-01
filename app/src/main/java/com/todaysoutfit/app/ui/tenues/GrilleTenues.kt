package com.todaysoutfit.app.ui.tenues

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.todaysoutfit.app.data.local.TenueComplete

// La largeur divisée par la hauteur
private const val FORMAT_CARTE = 0.72f

// Toutes les tenues dans des cartes, deux par ligne sur un téléphone
@Composable
fun GrilleTenues(
    tenues: List<TenueComplete>,
    etat: LazyGridState, // la position du défilement
    marges: PaddingValues,
    onOuvrir: (Long) -> Unit,
    enTete: @Composable () -> Unit, // défile avec les cartes
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        modifier = Modifier.fillMaxSize(),
        state = etat,
        contentPadding = marges,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val taille = Modifier.fillMaxWidth().aspectRatio(FORMAT_CARTE)
        item(span = { GridItemSpan(maxLineSpan) }) { enTete() }
        items(tenues, key = { it.tenue.id }) { CarteTenue(it, { onOuvrir(it.tenue.id) }, taille) }
    }
}
