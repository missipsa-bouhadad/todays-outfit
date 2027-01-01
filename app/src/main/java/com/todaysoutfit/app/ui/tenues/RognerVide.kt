package com.todaysoutfit.app.ui.tenues

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil3.imageLoader
import coil3.memory.MemoryCache
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.transformations
import coil3.size.Size
import coil3.transform.Transformation
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// En dessous de cette opacité (sur 255), un pixel compte comme vide
private const val OPACITE_MIN = 20

// La taille des photos, en pixels : assez pour rester nettes si on agrandit le vêtement
private const val TAILLE_PHOTO = 800

// La photo d'un vêtement, sans le vide autour
// La même demande pour le menu et pour l'espace : Coil garde l'image prête au lieu de la refaire
@Composable
fun photoRognee(photo: String): ImageRequest {
    val context = LocalContext.current
    return remember(photo) { demandePhoto(context, photo) }
}

private fun demandePhoto(context: Context, photo: String): ImageRequest =
    ImageRequest.Builder(context).data(photo).size(TAILLE_PHOTO).transformations(RognerVide()).build()

// Où Coil a rangé chaque photo chargée
private val cles = mutableMapOf<String, MemoryCache.Key>()
private val verrou = Mutex()

// Coil efface les photos les plus anciennes quand il manque de mémoire : on vérifie qu'elle y est encore
private fun enMemoire(context: Context, photo: String): Boolean =
    cles[photo]?.let { context.imageLoader.memoryCache?.get(it) } != null

// Charge ces photos et dit quand elles sont toutes prêtes
@Composable
fun photosPretes(photos: Set<String>): Boolean {
    val context = LocalContext.current
    val pretes by produceState(photos.all { enMemoire(context, it) }, photos) {
        photos.forEach { chargerPhoto(context, it) }
        value = true
    }
    return pretes
}

// Une seule photo à la fois, dans l'ordre des demandes. Sinon, l'écran se bloque pendant le chargement
private suspend fun chargerPhoto(context: Context, photo: String) {
    verrou.withLock {
        if (enMemoire(context, photo)) return
        val resultat = context.imageLoader.execute(demandePhoto(context, photo))
        (resultat as? SuccessResult)?.memoryCacheKey?.let { cles[photo] = it }
    }
}

// Coupe le vide transparent autour d'un vêtement sans fond, au moment de l'afficher
// Le fichier de la photo ne change pas. Une photo avec son fond reste entière
class RognerVide : Transformation() {
    // Permet à Coil de reconnaître une image déjà rognée, au lieu de recommencer
    override val cacheKey = "rogner_vide"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val pixels = IntArray(input.width * input.height)
        input.getPixels(pixels, 0, input.width, 0, 0, input.width, input.height)

        // ushr 24 : garde seulement l'opacité du pixel, sans sa couleur
        fun estVide(x: Int, y: Int) = pixels[y * input.width + x] ushr 24 < OPACITE_MIN

        // Cherche le plus petit rectangle qui contient tout le vêtement
        var gauche = input.width
        var haut = input.height
        var droite = -1
        var bas = -1
        for (y in 0 until input.height) {
            // Part de chaque bord et s'arrête au vêtement : l'intérieur n'est pas lu, c'est plus rapide
            var debut = 0
            while (debut < input.width && estVide(debut, y)) debut++
            if (debut == input.width) continue // ligne vide
            var fin = input.width - 1
            while (estVide(fin, y)) fin--

            gauche = minOf(gauche, debut)
            droite = maxOf(droite, fin)
            haut = minOf(haut, y)
            bas = y
        }
        // Image entièrement vide
        if (droite < 0) return input
        return Bitmap.createBitmap(input, gauche, haut, droite - gauche + 1, bas - haut + 1)
    }
}
