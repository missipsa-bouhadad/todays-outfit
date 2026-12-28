package com.todaysoutfit.app.ui.garderobe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.todaysoutfit.app.TodaysOutfitApp
import com.todaysoutfit.app.data.local.Vetement
import com.todaysoutfit.app.data.repository.VetementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Tout ce que l'écran doit afficher
data class EtatGardeRobe(
    // Seulement les vêtements acceptés par la recherche et les filtres
    val vetements: List<Vetement>,
    val filtres: Filtres,
    // Aucun vêtement enregistré ?
    val gardeRobeVide: Boolean,
)

// Donne à l'écran la liste des vêtements filtrée, toujours à jour
class GardeRobeViewModel(private val repository: VetementRepository) : ViewModel() {
    // MutableStateFlow : prévient ceux qui l'écoutent (ici c'est combine) quand sa valeur change
    // Filtres() : la valeur de départ, aucun filtre
    private val filtres = MutableStateFlow(Filtres())

    // le texte tapé s'affiche tout de suite (dans l'écran garde-robe qui écoute), sans attendre le tri des vêtements
    private val _recherche = MutableStateFlow("")
    // StateFlow : pour que l'écran puisse juste lire sans modifier
    val recherche: StateFlow<String> = _recherche.asStateFlow()

    // combine : refait le calcul quand les vêtements, les filtres ou la recherche changent
    // null : la base n'a pas encore répondu
    // viewModelScope : fait tourner ce travail sans bloquer l'écran, et l'arrête quand le ViewModel est détruit
    // WhileSubscribed(5000) : si l'écran disparaît plus de 5 s, la lecture de la base s'arrête, car plus personne ne regarde la liste
    val etat: StateFlow<EtatGardeRobe?> =
        combine(repository.vetements, filtres, _recherche) { vetements, filtres, recherche ->
            EtatGardeRobe(
                vetements = vetements.filter { filtres.accepte(it) && it.correspondA(recherche) },
                filtres = filtres,
                gardeRobeVide = vetements.isEmpty(),
            )

        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun changerRecherche(texte: String) {
        _recherche.value = texte
    }

    fun changerFiltres(nouveaux: Filtres) {
        filtres.value = nouveaux
    }

    fun supprimer(id: Long) {
        viewModelScope.launch { repository.supprimer(id) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as TodaysOutfitApp).container
                GardeRobeViewModel(container.vetementRepository)
            }
        }
    }
}
