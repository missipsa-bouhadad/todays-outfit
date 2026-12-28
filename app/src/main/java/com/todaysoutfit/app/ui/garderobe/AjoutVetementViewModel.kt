package com.todaysoutfit.app.ui.garderobe

import android.database.SQLException
import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.todaysoutfit.app.TodaysOutfitApp
import com.todaysoutfit.app.data.local.EtapeRetrait
import com.todaysoutfit.app.data.local.ModeleAbsentException
import com.todaysoutfit.app.data.local.RetraitFond
import com.todaysoutfit.app.data.local.StockagePhotos
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.local.estSansFond
import com.todaysoutfit.app.data.repository.VetementRepository
import com.todaysoutfit.app.domain.Categorie
import com.todaysoutfit.app.domain.Chaleur
import com.todaysoutfit.app.domain.Saison
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// Le nom du paramètre dans la route de modification, pas sa valeur
const val PARAM_ID = "id"

// En millisecondes
private const val DUREE_MIN_ETAPE = 800L

// Où en est le retrait du fond
sealed interface EtatRetrait {
    data class EnCours(val etape: EtapeRetrait) : EtatRetrait
    // L'utilisateur doit encore valider ou refuser ce résultat
    data class Termine(val photoSansFond: String) : EtatRetrait
    // modeleAbsent : il manque Internet pour la première utilisation. Sinon, la photo ne convient pas
    data class Echec(val modeleAbsent: Boolean) : EtatRetrait
}

// Tout ce que l'utilisateur a saisi, et ce que l'écran doit afficher
data class FormulaireVetement(
    val photo: String? = null,
    // null quand on ne retire pas de fond
    val retrait: EtatRetrait? = null,
    // Le rappel est affiché
    val rappelFond: Boolean = false,
    // Le retrait a déjà été essayé ou rappelé pour cette photo : on ne le rappelle plus
    val fondPropose: Boolean = false,
    // Retrait lancé depuis le rappel : valider le résultat enregistre aussi le vêtement
    val enregistrerApresRetrait: Boolean = false,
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
    // Tout est rempli, mais la photo est illisible ou la base de données a refusé l'enregistrement
    val echec: Boolean = false,
    val enregistre: Boolean = false,
)

// Garde la saisie pendant une rotation, et enregistre le vêtement (nouveau ou modifié)
class AjoutVetementViewModel(
    private val repository: VetementRepository,
    private val photos: StockagePhotos,
    private val retraitFond: RetraitFond,
    arguments: SavedStateHandle, // les valeurs données par la route
) : ViewModel() {
    // L'id du vêtement à modifier, null si on en ajoute un
    private val idVetement: Long? = arguments[PARAM_ID]
    // Le vêtement avant ses modifications, null si on en ajoute un
    private var original: Vetement? = null
    // Le retrait du fond en cours, gardé pour pouvoir l'annuler
    private var tacheRetrait: Job? = null

    // Version modifiable, réservée à ce fichier
    // En modification, le bouton reste désactivé tant que le vêtement n'est pas chargé
    private val _formulaire = MutableStateFlow(FormulaireVetement(enCours = idVetement != null))
    // Le même formulaire en lecture seule, pour l'écran
    val formulaire: StateFlow<FormulaireVetement> = _formulaire.asStateFlow()

    // S'exécute une fois, à l'ouverture du formulaire : en modification, lance le chargement du vêtement
    init {
        if (idVetement != null) viewModelScope.launch { charger(idVetement) }
    }

    // Remplit le formulaire avec le vêtement à modifier
    private suspend fun charger(id: Long) {
        val vetement = repository.trouver(id) ?: return
        original = vetement
        _formulaire.update {
            FormulaireVetement(
                // Utile dans ce cas : Android ferme l'app pendant qu'on prend une photo, puis la rouvre.
                // La nouvelle photo peut arriver avant ce chargement donc, on ne la remplace pas par l'ancienne
                photo = it.photo ?: vetement.photo,
                retrait = it.retrait,
                nom = vetement.nom.orEmpty(),
                couleur = vetement.couleur.orEmpty(),
                categorie = vetement.categorie,
                saisons = vetement.saisons.toSet(),
                chaleur = vetement.chaleur,
                impermeable = vetement.impermeable,
            )
        }
    }

    fun changerPhoto(photo: String) =
        _formulaire.update { it.copy(photo = photo, fondPropose = false, echec = false) }

    fun retirerFond(puisEnregistrer: Boolean) {
        val photo = _formulaire.value.photo ?: return
        tacheRetrait?.cancel()
        _formulaire.update {
            it.copy(
                retrait = EtatRetrait.EnCours(EtapeRetrait.DEBUT),
                rappelFond = false,
                fondPropose = true,
                enregistrerApresRetrait = puisEnregistrer,
            )
        }
        tacheRetrait = viewModelScope.launch {
            val resultat = try {
                val photoSansFond = retraitFond.retirer(photo) { etape ->
                    _formulaire.update { it.copy(retrait = EtatRetrait.EnCours(etape)) }
                    // Laisse le temps de lire le texte : certaines étapes sont très rapides
                    delay(DUREE_MIN_ETAPE)
                }
                EtatRetrait.Termine(photoSansFond)
            } catch (e: IOException) {
                Log.e("AjoutVetement", "Retrait du fond impossible", e)
                EtatRetrait.Echec(modeleAbsent = e is ModeleAbsentException)
            }
            _formulaire.update { it.copy(retrait = resultat) }
        }
    }

    // L'utilisateur est content du résultat : il remplace la photo
    fun validerSansFond(photoSansFond: String) {
        _formulaire.update { it.copy(photo = photoSansFond, retrait = null) }
        if (_formulaire.value.enregistrerApresRetrait) enregistrer()
    }

    // Annule le retrait en cours, ou refuse son résultat : la photo garde son fond
    fun annulerRetrait() {
        tacheRetrait?.cancel()
        _formulaire.update { it.copy(retrait = null) }
    }

    fun fermerRappel() = _formulaire.update { it.copy(rappelFond = false) }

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

        // Une photo déjà enregistrée avec son fond a été acceptée ainsi : pas de rappel
        if (saisie.photo != original?.photo && !estSansFond(saisie.photo) && !saisie.fondPropose) {
            _formulaire.update { it.copy(rappelFond = true, fondPropose = true) }
            return
        }

        _formulaire.update { it.copy(enCours = true, rappelFond = false, echec = false) }
        // viewModelScope est un scope fourni par Android : il arrête le travail si on quitte le formulaire
        // launch lance le travail sans bloquer l'écran
        viewModelScope.launch {
            try {
                val ancien = original
                // Une photo inchangée n'est pas recopiée (sinon elle perdrait en qualité à chaque fois)
                val photoChangee = saisie.photo != ancien?.photo
                val vetement = Vetement(
                    // 0 : pour que la base choisit l'id du nouveau vêtement
                    id = ancien?.id ?: 0,
                    photo = if (photoChangee) photos.copier(saisie.photo) else saisie.photo,
                    categorie = saisie.categorie,
                    saisons = saisie.saisons.sorted(),
                    // Un champ laissé vide est enregistré comme null
                    nom = saisie.nom.trim().ifEmpty { null },
                    couleur = saisie.couleur.trim().ifEmpty { null },
                    chaleur = saisie.chaleur,
                    impermeable = saisie.impermeable,
                )
                // ancien = original, que seul charger() remplit, et uniquement en modification.
                // null : c'est donc un ajout
                if (ancien == null) {
                    repository.ajouter(vetement)
                } else {
                    repository.modifier(vetement)
                    // Après l'enregistrement : s'il échoue, le vêtement a encore son ancienne photo
                    if (photoChangee) photos.effacer(ancien.photo)
                }
                photos.viderPhotosTemporaires()
                _formulaire.update { it.copy(enCours = false, enregistre = true) }
            } catch (e: IOException) {
                // La photo est illisible ou impossible à copier
                signalerEchec(e)
            } catch (e: SQLException) {
                // La base de données a refusé l'enregistrement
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
                // Crée le ViewModel avec les objets dont il a besoin
                AjoutVetementViewModel(
                    container.vetementRepository,
                    container.stockagePhotos,
                    container.retraitFond,
                    createSavedStateHandle(), // crée arguments, avec les paramètres de la route (l'id du vêtement à modifier)
                )
            }
        }
    }
}
