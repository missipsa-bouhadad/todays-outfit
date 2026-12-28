package com.todaysoutfit.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

// Ce fichier retire le fond d'une photo avec ML Kit. Il ne s'occupe pas de l'affichage

// Les étapes du retrait, dans l'ordre
// TELECHARGEMENT : le modèle d'IA qui reconnaît le vêtement, seulement la première fois
enum class EtapeRetrait { DEBUT, TELECHARGEMENT, DECOUPE, FINITION }

// Le modèle n'est pas sur le téléphone, et on n'a pas pu le télécharger
class ModeleAbsentException(message: String) : IOException(message)

// Retire le fond d'une photo avec ML Kit, l'outil de Google
// Tout se fait sur le téléphone : la photo n'est pas envoyée sur Internet
class RetraitFond(private val context: Context, private val photos: StockagePhotos) {
    // by lazy : créé seulement au premier retrait
    private val outil by lazy {
        SubjectSegmentation.getClient(SubjectSegmenterOptions.Builder().enableForegroundBitmap().build())
    }

    // Renvoie le chemin de la photo sans fond (temporaire, tant que le vêtement n'est pas enregistré)
    suspend fun retirer(photo: String, onEtape: suspend (EtapeRetrait) -> Unit): String {
        try {
            // onEtape : appelée au début de chaque étape, pour tenir l'utilisateur au courant
            onEtape(EtapeRetrait.DEBUT)
            val original = photos.lire(photo)
            installerModele(onEtape)

            onEtape(EtapeRetrait.DECOUPE)
            // await : attend la réponse de Google sans bloquer l'écran
            val resultat = outil.process(InputImage.fromBitmap(original, 0)).await()
            val image = resultat.foregroundBitmap
            // Si rien n'est reconnu, ML Kit renvoie une image toute transparente
            if (image == null || estVide(image)) throw IOException("Aucun vêtement reconnu")

            onEtape(EtapeRetrait.FINITION)
            return photos.garderSansFondTemporaire(image)
        } catch (e: MlKitException) {
            throw IOException(e)
        } catch (e: ApiException) {
            // Les services Google sont absents ou indisponibles
            throw IOException(e)
        }
    }

    private suspend fun estVide(image: Bitmap): Boolean = withContext(Dispatchers.Default) {
        val pixels = IntArray(image.width * image.height)
        image.getPixels(pixels, 0, image.width, 0, 0, image.width, image.height)
        pixels.all { Color.alpha(it) == 0 }
    }

    // La première fois, les services Google téléchargent le modèle : il faut Internet
    private suspend fun installerModele(onEtape: suspend (EtapeRetrait) -> Unit) {
        val modules = ModuleInstall.getClient(context)
        if (modules.areModulesAvailable(outil).await().areModulesAvailable()) return

        // Sans Internet, Google pourrait mettre le téléchargement en attente : on prévient tout de suite
        if (!internetDisponible()) throw ModeleAbsentException("Pas d'Internet")
        onEtape(EtapeRetrait.TELECHARGEMENT)
        modules.installModules(ModuleInstallRequest.newBuilder().addApi(outil).build()).await()
        // installModules lance le téléchargement sans attendre la fin : on vérifie chaque seconde
        withTimeoutOrNull(3.minutes) {
            while (!modules.areModulesAvailable(outil).await().areModulesAvailable()) {
                if (!internetDisponible()) throw ModeleAbsentException("Internet coupé pendant le téléchargement")
                delay(1.seconds)
            }
        } ?: throw ModeleAbsentException("Téléchargement trop long")
    }

    private fun internetDisponible(): Boolean {
        val connexion = context.getSystemService(ConnectivityManager::class.java)
        // VALIDATED : Android a vérifié que le réseau donne vraiment accès à Internet
        return connexion.getNetworkCapabilities(connexion.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }
}
