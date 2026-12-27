package com.todaysoutfit.app.ui.garderobe

import com.todaysoutfit.app.data.local.Vetement
import java.text.Normalizer

// Une fonction d'extension qu'on ajoute à Vetement !
// Vérifie que tous les mots tapés dans la recherche se trouvent dans un texte qui regroupe le nom, la couleur et la catégorie du vêtement.
fun Vetement.correspondA(recherche: String): Boolean {
    val texte = simplifier("${nom.orEmpty()} ${couleur.orEmpty()} ${categorie.name}")
    return simplifier(recherche).split(" ").all { mot -> mot in texte }
}

// Enlève les accents, les majuscules et les tirets : « Foncé » devient « fonce »
private fun simplifier(texte: String): String =
    // NFD sépare chaque lettre de son accent, puis \p{Mn} retire les accents
    Normalizer.normalize(texte, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}"), "")
        .replace(Regex("[-_]"), " ")
        .lowercase()
        .trim()
