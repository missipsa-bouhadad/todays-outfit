package com.todaysoutfit.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.todaysoutfit.app.ui.navigation.AppNavigation
import com.todaysoutfit.app.ui.theme.TodaysOutfitTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val autorisationLocalisation = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { autorise ->
        if (autorise) actualiserLocalisation()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Pour dessiner l'app sur tout l'écran, même derrière la barre d'état (heure, batterie)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            TodaysOutfitTheme {
                AppNavigation()
            }
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            actualiserLocalisation()
        } else {
            autorisationLocalisation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    private fun actualiserLocalisation() {
        lifecycleScope.launch {
            try {
                (application as TodaysOutfitApp).container.localisationService.actualiser()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainActivity", "Localisation impossible", e)
            }
        }
    }
}
