package com.todaysoutfit.app.ui.tenues

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.todaysoutfit.app.data.local.TenueComplete

// Une tenue enregistrée, agrandie ou réduite pour remplir la place disponible, sans le vide autour
// Elle apparaît en fondu quand toutes ses photos sont prêtes
@Composable
fun TenueAffichee(tenue: TenueComplete, modifier: Modifier = Modifier) {
    val vetementsPoses = tenue.vetements.sortedBy { it.place.ordre }.map {
        VetementPose(it.vetement, it.place.x, it.place.y, it.place.taille, it.place.rotation)
    }
    if (vetementsPoses.isEmpty()) return
    val pretes = photosPretes(vetementsPoses.map { it.vetement.photo }.toSet())
    val opacite by animateFloatAsState(if (pretes) 1f else 0f, label = "opacité")

    // Le rectangle qui contient tous les vêtements. L'unité est la largeur de l'espace, comme pour taille
    val gauche = vetementsPoses.minOf { it.x - it.taille / 2 }
    val droite = vetementsPoses.maxOf { it.x + it.taille / 2 }
    val haut = vetementsPoses.minOf { it.y - it.taille / 2 }
    val bas = vetementsPoses.maxOf { it.y + it.taille / 2 }

    BoxWithConstraints(modifier.graphicsLayer { alpha = opacite }) {
        if (!pretes) return@BoxWithConstraints
        // La plus grande largeur d'espace pour laquelle ce rectangle tient en entier
        val largeur = minOf(maxWidth / (droite - gauche), maxHeight / (bas - haut))
        Box(
            // Met le centre du rectangle au centre de la place disponible
            Modifier.offset(
                x = maxWidth / 2 - largeur * ((gauche + droite) / 2),
                y = maxHeight / 2 - largeur * ((haut + bas) / 2),
            ),
        ) {
            for (vetementPose in vetementsPoses) {
                key(vetementPose.vetement.id) { PhotoVetementPose(vetementPose, largeur) }
            }
        }
    }
}
