package com.todaysoutfit.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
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
private const val QUALITE = 85
private const val PREFIXE_SANS_FOND = "sans_fond_"

// WebP : léger, et garde la transparence. WEBP_LOSSY n'existe que depuis Android 11
// SDK_INT : c'est le numéro de la version d'Android du téléphone sur lequel l'app tourne
private val FORMAT = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { // R : Android 11 (API 30)
    Bitmap.CompressFormat.WEBP_LOSSY
} else {
    @Suppress("DEPRECATION") // cache l'avertissement : WEBP est un ancien nom, mais le seul avant Android 11
    Bitmap.CompressFormat.WEBP
}

// Le nom du fichier indique si on a retiré le fond de la photo ?
fun estSansFond(photo: String) = File(photo).name.startsWith(PREFIXE_SANS_FOND)

// Garde les photos des vêtements dans le stockage privé de l'app
class StockagePhotos(private val context: Context) {
    private val dossierPhotos = File(context.filesDir, "photos")
    // Photos de la caméra et photos sans fond : celles gardées sont copiées dans dossierPhotos, puis tout est supprimé
    private val dossierTemporaire = File(context.cacheDir, "appareil_photo")

    // Donne l'adresse où la caméra enregistrera la photo
    fun nouvellePhotoTemporaire(): Uri {
        // Crée le dossier s'il n'existe pas
        dossierTemporaire.mkdirs()
        // Choisit un nom unique pour la photo
        val fichier = File(dossierTemporaire, "${UUID.randomUUID()}.jpg")
        // FileProvider autorise l'application photo à écrire dans ce fichier privé
        return FileProvider.getUriForFile(context, "${context.packageName}.photos", fichier)
    }

    // Lit la photo en la réduisant
    suspend fun lire(photo: String): Bitmap {
        // Coil lit la photo, la réduit et la remet dans le bon sens
        val requete = ImageRequest.Builder(context)
            .data(photo)
            .size(TAILLE_MAX) // la réduire à TAILLE_MAX maximum
            .allowHardware(false) // permet de la modifier ensuite
            .build()

        // Lire la photo
        val image = (context.imageLoader.execute(requete) as? SuccessResult)?.image
            ?: throw IOException("Photo illisible")
        return image.toBitmap()
    }

    // Copie la photo en la réduisant, et renvoie le chemin du nouveau fichier
    suspend fun copier(photo: String): String {
        if (estSansFond(photo)) return copierSansFond(photo)
        return ecrire(lire(photo), File(dossierPhotos, "${UUID.randomUUID()}.webp"))
    }

    // Garde le résultat le temps que l'utilisateur le valide et enregistre le vêtement
    suspend fun garderSansFondTemporaire(image: Bitmap): String =
        ecrire(image, File(dossierTemporaire, nomSansFond()))

    // Déjà réduite et compressée : on la copie telle quelle
    private suspend fun copierSansFond(chemin: String): String = withContext(Dispatchers.IO) {
        File(chemin).copyTo(File(dossierPhotos, nomSansFond())).path
    }

    private fun nomSansFond() = "$PREFIXE_SANS_FOND${UUID.randomUUID()}.webp"

    // Écrit l'image dans le fichier, et renvoie son chemin
    private suspend fun ecrire(image: Bitmap, fichier: File): String = withContext(Dispatchers.IO) {
        fichier.parentFile?.mkdirs()
        fichier.outputStream().use { sortie -> image.compress(FORMAT, QUALITE, sortie) }
        fichier.path
    }

    // Efface une photo remplacée par une autre
    suspend fun effacer(chemin: String) {
        withContext(Dispatchers.IO) { File(chemin).delete() }
    }

    // Supprime les photos temporaires (une fois le vêtement enregistré)
    fun viderPhotosTemporaires() {
        dossierTemporaire.deleteRecursively()
    }
}
