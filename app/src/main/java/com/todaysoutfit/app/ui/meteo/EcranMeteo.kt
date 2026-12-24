package com.todaysoutfit.app.ui.meteo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.todaysoutfit.app.R

// Écran provisoire : seulement son titre pour l'instant
@Composable
fun EcranMeteo() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.onglet_meteo), style = MaterialTheme.typography.headlineSmall)
    }
}
