package com.todaysoutfit.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

private const val TAILLE_MAX = 1280
private const val QUALITE_JPEG = 85

// Garde les photos des vêtements dans le stockage privé de l'app
class StockagePhotos(private val context: Context) {
    private val dossierPhotos = File(context.filesDir, "photos")
    // Photos temporaires de la caméra : celle gardée est copiée dans dossierPhotos, puis tout est supprimé
    private val dossierAppareilPhoto = File(context.cacheDir, "appareil_photo")

    // Donne l'adresse où la caméra enregistrera la photo
    fun nouvellePhotoTemporaire(): Uri {
        // Crée le dossier s'il n'existe pas
        dossierAppareilPhoto.mkdirs()
        // Choisit un nom unique pour la photo
        val fichier = File(dossierAppareilPhoto, "${UUID.randomUUID()}.jpg")
        // FileProvider autorise l'application photo à écrire dans ce fichier privé
        return FileProvider.getUriForFile(context, "${context.packageName}.photos", fichier)
    }

    // Copie la photo en la réduisant, et renvoie le chemin du nouveau fichier
    suspend fun copier(photo: String): String {
        // Coil lit la photo, la réduit et la remet dans le bon sens
        val requete = ImageRequest.Builder(context)
            .data(photo)
            .size(TAILLE_MAX) // la réduire à TAILLE_MAX maximum
            .allowHardware(false) // permet de la modifier ensuite
            .build()

        // Lire la photo
        val image = (context.imageLoader.execute(requete) as? SuccessResult)?.image
            ?: throw IOException("Photo illisible")

        return withContext(Dispatchers.IO) {
            dossierPhotos.mkdirs()
            val fichier = File(dossierPhotos, "${UUID.randomUUID()}.jpg")
            // écrit l'image en JPEG, sur fond blanc
            fichier.outputStream().use { sortie ->
                surFondBlanc(image.toBitmap()).compress(Bitmap.CompressFormat.JPEG, QUALITE_JPEG, sortie)
            }
            fichier.path // renvoie le chemin
        }
    }

    // Efface une photo remplacée par une autre
    suspend fun effacer(chemin: String) {
        withContext(Dispatchers.IO) { File(chemin).delete() }
    }

    // Supprime les photos temporaires de la caméra (une fois le vêtement enregistré)
    fun viderPhotosTemporaires() {
        dossierAppareilPhoto.deleteRecursively()
    }

    // Pose la photo sur un fond blanc, avant de l'enregistrer en JPEG
    // Sans cela, les parties transparentes d'une image (PNG détouré) deviendraient noires
    private fun surFondBlanc(photo: Bitmap): Bitmap {
        // Créer une image vide, de la même taille
        val resultat = createBitmap(photo.width, photo.height)
        // Ce qui nous permet de dessiner dessus
        Canvas(resultat).apply {
            drawColor(Color.WHITE) // on peint tout en blanc
            drawBitmap(photo, 0f, 0f, null) // on pose la photo par-dessus a partir du coin haut-gauche
        }
        return resultat
    }
}
