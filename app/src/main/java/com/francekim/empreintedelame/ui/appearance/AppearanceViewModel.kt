package com.francekim.empreintedelame.ui.appearance

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.francekim.empreintedelame.data.preferences.AppPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Réglage d'affichage « Fond noir » (écrans OLED), partagé par toute l'appli. */
class AppearanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppPreferencesRepository(application)

    val blackBackground: StateFlow<Boolean> = repo.blackBackground.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.Eagerly,
        initialValue = false
    )

    fun setBlackBackground(enabled: Boolean) {
        viewModelScope.launch { repo.setBlackBackground(enabled) }
    }
}
