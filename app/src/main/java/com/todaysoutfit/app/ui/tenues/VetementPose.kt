package com.todaysoutfit.app.ui.tenues

import com.todaysoutfit.app.data.local.TenueComplete
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.domain.Categorie

private const val TAILLE_MIN = 0.15f
private const val TAILLE_MAX = 1.2f

// Un vêtement posé dans l'espace (mêmes unités que TenueEnregistreeVetement)
data class VetementPose(
    val vetement: Vetement,
    val x: Float,
    val y: Float,
    val taille: Float,
    val rotation: Float = 0f,
) {
    // Le centre ne sort jamais de l'espace : on peut toujours rattraper le vêtement
    // hauteur : celle de l'espace, dans la même unité que y
    fun deplacer(dx: Float, dy: Float, hauteur: Float) =
        copy(x = (x + dx).coerceIn(0f, 1f), y = (y + dy).coerceIn(0f, hauteur))

    fun transformer(facteur: Float, angle: Float) =
        copy(taille = (taille * facteur).coerceIn(TAILLE_MIN, TAILLE_MAX), rotation = (rotation + angle) % 360)
}

// Les vêtements d'une tenue enregistrée avec leur place, le dernier est devant
fun TenueComplete.vetementsPoses(): List<VetementPose> = vetements.sortedBy { it.place.ordre }.map {
    VetementPose(it.vetement, it.place.x, it.place.y, it.place.taille, it.place.rotation)
}

// Pose un vêtement au centre, comme sur une personne : le haut touche le bas, les chaussures sont dessous
// Le bas de l'espace reste vide : la ligne de vêtements est dessus
// dejaPoses : le nombre de vêtements de la même catégorie, pour ne pas les poser exactement au même endroit
fun poser(vetement: Vetement, dejaPoses: Int, hauteur: Float): VetementPose {
    val vetementPose = when (vetement.categorie) {
        Categorie.COUVRE_CHEF -> VetementPose(vetement, x = 0.5f, y = 0.12f, taille = 0.24f)
        Categorie.HAUT -> VetementPose(vetement, x = 0.5f, y = 0.4f, taille = 0.6f)
        Categorie.VESTE -> VetementPose(vetement, x = 0.74f, y = 0.48f, taille = 0.47f)
        Categorie.MANTEAU -> VetementPose(vetement, x = 0.74f, y = 0.6f, taille = 0.64f)
        Categorie.ROBE -> VetementPose(vetement, x = 0.5f, y = 0.7f, taille = 0.85f)
        Categorie.BAS -> VetementPose(vetement, x = 0.5f, y = 0.94f, taille = 0.76f)
        Categorie.CHAUSSURES -> VetementPose(vetement, x = 0.5f, y = 1.42f, taille = 0.36f)
        Categorie.ACCESSOIRE -> VetementPose(vetement, x = 0.14f, y = 0.92f, taille = 0.21f)
        Categorie.AUTRE -> VetementPose(vetement, x = 0.5f, y = 0.76f, taille = 0.3f)
    }
    return vetementPose.deplacer(dejaPoses * 0.06f, dejaPoses * 0.12f, hauteur)
}
