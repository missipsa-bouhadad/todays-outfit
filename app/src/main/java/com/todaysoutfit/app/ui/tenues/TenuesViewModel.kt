package com.todaysoutfit.app.ui.tenues

import android.database.SQLException
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.todaysoutfit.app.TodaysOutfitApp
import com.todaysoutfit.app.data.local.TenueComplete
import com.todaysoutfit.app.data.repository.TenueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Donne à l'écran les tenues enregistrées, toujours à jour
class TenuesViewModel(private val repository: TenueRepository) : ViewModel() {
    // null : la base n'a pas encore répondu
    val tenues: StateFlow<List<TenueComplete>?> =
        repository.tenues.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // La base de données a refusé le nouveau nom
    private val _echecNom = MutableStateFlow(false)
    val echecNom: StateFlow<Boolean> = _echecNom.asStateFlow()

    fun renommer(id: Long, nom: String) {
        if (nom.isBlank()) return
        _echecNom.value = false
        viewModelScope.launch {
            try {
                repository.renommer(id, nom.trim())
            } catch (e: SQLException) {
                Log.e("Tenues", "Nom non modifié", e)
                _echecNom.value = true
            }
        }
    }

    // Pour ne pas revoir l'erreur en ouvrant une autre tenue
    fun oublierEchec() {
        _echecNom.value = false
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                TenuesViewModel((this[APPLICATION_KEY] as TodaysOutfitApp).container.tenueRepository)
            }
        }
    }
}
