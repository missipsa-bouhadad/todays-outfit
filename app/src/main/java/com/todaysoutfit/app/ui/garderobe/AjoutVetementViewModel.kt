package com.todaysoutfit.app.ui.garderobe

import android.database.SQLException
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.todaysoutfit.app.TodaysOutfitApp
import com.todaysoutfit.app.data.local.StockagePhotos
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.repository.VetementRepository
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// Tout ce que l'utilisateur a saisi, et ce que l'écran doit afficher
data class FormulaireVetement(
    val photo: String? = null,
    val nom: String = "",
    val couleur: String = "",
    val categorie: Categorie? = null,
    val saisons: Set<Saison> = emptySet(),
    val chaleur: Chaleur = Chaleur.MOYEN,
    val impermeable: Boolean = false,
    // Les erreurs s'affichent seulement après un premier essai d'enregistrement
    val afficherErreurs: Boolean = false,
    // Enregistrement en cours : le bouton est désactivé pour éviter un double enregistrement
    val enCours: Boolean = false,
    // Tout est rempli, mais la photo est illisible ou la base de données a refusé l'ajout
    val echec: Boolean = false,
    val enregistre: Boolean = false,
)

// Garde la saisie pendant une rotation, et enregistre le vêtement
class AjoutVetementViewModel(
    private val repository: VetementRepository,
    private val photos: StockagePhotos,
) : ViewModel() {
    // Version modifiable, réservée à ce fichier
    private val _formulaire = MutableStateFlow(FormulaireVetement())
    // Le même formulaire en lecture seule, pour l'écran
    val formulaire: StateFlow<FormulaireVetement> = _formulaire.asStateFlow()

    fun changerPhoto(photo: String) = _formulaire.update { it.copy(photo = photo, echec = false) }

    fun changerNom(nom: String) = _formulaire.update { it.copy(nom = nom) }

    fun changerCouleur(couleur: String) = _formulaire.update { it.copy(couleur = couleur) }

    fun changerCategorie(categorie: Categorie) = _formulaire.update { it.copy(categorie = categorie) }

    // Ajoute la saison, ou l'enlève si elle était déjà choisie
    fun changerSaison(saison: Saison) = _formulaire.update {
        it.copy(saisons = if (saison in it.saisons) it.saisons - saison else it.saisons + saison)
    }

    fun changerChaleur(chaleur: Chaleur) = _formulaire.update { it.copy(chaleur = chaleur) }

    fun changerImpermeable(impermeable: Boolean) = _formulaire.update { it.copy(impermeable = impermeable) }

    fun nouvellePhotoTemporaire(): Uri = photos.nouvellePhotoTemporaire()

    fun enregistrer() {
        // Le formulaire tel qu'il est au moment du clic
        val saisie = _formulaire.value
        // Évite d'enregistrer deux fois si on touche le bouton deux fois
        if (saisie.enCours || saisie.enregistre) return
        if (saisie.photo == null || saisie.categorie == null || saisie.saisons.isEmpty()) {
            _formulaire.update { it.copy(afficherErreurs = true) }
            return
        }

        _formulaire.update { it.copy(enCours = true, echec = false) }
        // viewModelScope est un scope fourni par Android : il arrête le travail si on quitte le formulaire
        // launch lance le travail sans bloquer l'écran
        viewModelScope.launch {
            try {
                val chemin = photos.copier(saisie.photo)
                repository.ajouter(
                    Vetement(
                        photo = chemin,
                        categorie = saisie.categorie,
                        saisons = saisie.saisons.sorted(),
                        // Un champ laissé vide est enregistré comme null
                        nom = saisie.nom.trim().ifEmpty { null },
                        couleur = saisie.couleur.trim().ifEmpty { null },
                        chaleur = saisie.chaleur,
                        impermeable = saisie.impermeable,
                    ),
                )
                photos.viderPhotosTemporaires()
                _formulaire.update { it.copy(enCours = false, enregistre = true) }
            } catch (e: IOException) {
                // La photo est illisible ou impossible à copier
                signalerEchec(e)
            } catch (e: SQLException) {
                // La base de données a refusé l'ajout
                signalerEchec(e)
            }
        }
    }

    // Affiche le message d'échec et réactive le bouton, pour pouvoir réessayer
    private fun signalerEchec(erreur: Exception) {
        Log.e("AjoutVetement", "Enregistrement impossible", erreur)
        _formulaire.update { it.copy(enCours = false, echec = true) }
    }

    // companion object : on déclare ce qu'on utilise avec le nom de la classe, sans l'instancier (équivalent de static en Java)
    companion object {
        // Explique à Android comment créer ce ViewModel, avec les objets de AppContainer
        val Factory = viewModelFactory {
            initializer {
                // Récupère AppContainer, à partir de l'app en cours
                val container = (this[APPLICATION_KEY] as TodaysOutfitApp).container
                // Crée le ViewModel avec les deux objets dont il a besoin
                AjoutVetementViewModel(container.vetementRepository, container.stockagePhotos)
            }
        }
    }
}
