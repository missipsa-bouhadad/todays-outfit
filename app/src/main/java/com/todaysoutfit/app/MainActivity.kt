package com.todaysoutfit.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.todaysoutfit.app.ui.navigation.AppNavigation
import com.todaysoutfit.app.ui.theme.TodaysOutfitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Pour dessiner l'app sur tout l'écran, même derrière la barre d'état (heure, batterie)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            TodaysOutfitTheme {
                AppNavigation()
            }
        }
    }
}
