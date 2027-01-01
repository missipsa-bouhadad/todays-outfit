package com.todaysoutfit.app.ui.tenues

import android.database.SQLException
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.todaysoutfit.app.TodaysOutfitApp
import com.todaysoutfit.app.data.local.TenueEnregistree
import com.todaysoutfit.app.data.local.TenueEnregistreeVetement
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.repository.TenueRepository
import com.todaysoutfit.app.data.repository.VetementRepository
import com.todaysoutfit.app.ui.garderobe.PARAM_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Les limites du serveur de partage
const val VETEMENTS_MAX = 15
const val NOM_MAX = 80

data class FormulaireTenue(
    val nom: String = "",
    // false : on écrit le nom. true : on place les vêtements
    val nomValide: Boolean = false,
    // Dans l'ordre d'affichage : la dernière est devant les autres
    val vetementsPoses: List<VetementPose> = emptyList(),
    // Les mêmes vêtements, dans l'ordre où on les a ajoutés
    val choisis: List<Vetement> = emptyList(),
    // L'id du vêtement sélectionné, null si aucun ne l'est
    val selection: Long? = null,
    // La hauteur de l'espace à l'écran, mesurée avec sa largeur (2 : deux fois plus haut que large)
    val hauteurEspace: Float = 2f,
    val enCours: Boolean = false,
    // La base de données a refusé l'enregistrement
    val echec: Boolean = false,
    val enregistre: Boolean = false,
    // Les vêtements à l'ouverture de l'écran : aucun pour une nouvelle tenue
    val depart: List<VetementPose> = emptyList(),
) {
    // true : quitter l'écran ferait perdre des changements
    val modifiee get() = vetementsPoses != depart
}

// Garde la tenue en cours de composition (nouvelle ou modifiée)
class ComposerTenueViewModel(
    private val tenues: TenueRepository,
    vetements: VetementRepository,
    arguments: SavedStateHandle, // les valeurs données par la route
) : ViewModel() {
    // L'id de la tenue à modifier, null si on en compose une nouvelle
    private val idTenue: Long? = arguments[PARAM_ID]
    val modification = idTenue != null

    // En modification, on passe l'étape du nom et on attend le chargement de la tenue
    private val _formulaire = MutableStateFlow(FormulaireTenue(nomValide = modification, enCours = modification))
    val formulaire: StateFlow<FormulaireTenue> = _formulaire.asStateFlow()

    // null tant que la base n'a pas répondu
    val gardeRobe: StateFlow<List<Vetement>?> =
        vetements.vetements.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        if (idTenue != null) viewModelScope.launch { charger(idTenue) }
    }

    private suspend fun charger(id: Long) {
        val tenue = tenues.trouver(id) ?: return
        val vetementsPoses = tenue.vetementsPoses()
        _formulaire.update {
            it.copy(
                nom = tenue.tenue.nom,
                vetementsPoses = vetementsPoses,
                depart = vetementsPoses,
                choisis = tenue.vetements.map { place -> place.vetement }.sortedBy { vetement -> vetement.categorie },
                enCours = false,
            )
        }
    }

    fun changerNom(nom: String) = _formulaire.update { it.copy(nom = nom.take(NOM_MAX)) }

    fun validerNom() = _formulaire.update { it.copy(nomValide = it.nom.isNotBlank()) }

    // Revient au nom, sans perdre les vêtements déjà placés
    fun revenirAuNom() = _formulaire.update { it.copy(nomValide = false, echec = false) }

    fun changerHauteur(hauteur: Float) = _formulaire.update { it.copy(hauteurEspace = hauteur) }

    // Sélectionne le vêtement et le met devant les autres
    fun selectionner(id: Long) = _formulaire.update { formulaire ->
        val (choisie, autres) = formulaire.vetementsPoses.partition { it.vetement.id == id }
        formulaire.copy(vetementsPoses = autres + choisie, selection = id)
    }

    fun deselectionner() = _formulaire.update { it.copy(selection = null) }

    fun deplacer(id: Long, dx: Float, dy: Float) = changerVetementPose(id) {
        it.deplacer(dx, dy, _formulaire.value.hauteurEspace)
    }

    fun transformer(id: Long, facteur: Float, angle: Float) = changerVetementPose(id) { it.transformer(facteur, angle) }

    private fun changerVetementPose(id: Long, changement: (VetementPose) -> VetementPose) =
        _formulaire.update { formulaire ->
            formulaire.copy(
                vetementsPoses = formulaire.vetementsPoses.map { if (it.vetement.id == id) changement(it) else it },
            )
        }

    // Retire le vêtement de la tenue, pas de la garde-robe
    fun retirer(id: Long) = _formulaire.update { formulaire ->
        formulaire.copy(
            vetementsPoses = formulaire.vetementsPoses.filter { it.vetement.id != id },
            choisis = formulaire.choisis.filter { it.id != id },
            selection = null,
        )
    }

    // Ajoute le vêtement à la tenue, ou le retire s'il y est déjà
    fun basculer(vetement: Vetement) {
        val vetementsPoses = _formulaire.value.vetementsPoses
        if (vetementsPoses.any { it.vetement.id == vetement.id }) return retirer(vetement.id)
        if (vetementsPoses.size >= VETEMENTS_MAX) return
        val dejaPoses = vetementsPoses.count { it.vetement.categorie == vetement.categorie }
        _formulaire.update {
            it.copy(
                vetementsPoses = it.vetementsPoses + poser(vetement, dejaPoses, it.hauteurEspace),
                choisis = it.choisis + vetement,
                selection = null,
            )
        }
    }

    fun enregistrer() {
        val saisie = _formulaire.value
        // Évite d'enregistrer deux fois si on touche le bouton deux fois
        if (saisie.enCours || saisie.enregistre) return
        if (saisie.nom.isBlank() || saisie.vetementsPoses.isEmpty()) return

        _formulaire.update { it.copy(enCours = true, echec = false) }
        viewModelScope.launch {
            val places = saisie.vetementsPoses.mapIndexed { ordre, vetementPose ->
                TenueEnregistreeVetement(
                    tenueId = 0, // remplacé par le vrai id dans TenueDao
                    vetementId = vetementPose.vetement.id,
                    x = vetementPose.x,
                    y = vetementPose.y,
                    taille = vetementPose.taille,
                    rotation = vetementPose.rotation,
                    ordre = ordre,
                )
            }
            try {
                if (idTenue == null) tenues.ajouter(TenueEnregistree(nom = saisie.nom.trim()), places)
                else tenues.remplacerVetements(idTenue, places)
                _formulaire.update { it.copy(enCours = false, enregistre = true) }
            } catch (e: SQLException) {
                Log.e("ComposerTenue", "Enregistrement impossible", e)
                _formulaire.update { it.copy(enCours = false, echec = true) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as TodaysOutfitApp).container
                ComposerTenueViewModel(container.tenueRepository, container.vetementRepository, createSavedStateHandle())
            }
        }
    }
}
