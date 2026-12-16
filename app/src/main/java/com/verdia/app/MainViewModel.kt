package com.verdia.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdia.app.data.preferences.UserSettings
import com.verdia.app.data.repository.AuthRepository
import com.verdia.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Estado global: si hay sesión iniciada (decide la pantalla inicial) y los ajustes de tema. */
sealed interface AppState {
    data object Loading : AppState
    data class Ready(val isLoggedIn: Boolean, val settings: UserSettings) : AppState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val appState: StateFlow<AppState> = combine(
        authRepository.sessionUserId,
        settingsRepository.settings
    ) { userId, settings ->
        AppState.Ready(isLoggedIn = userId != null, settings = settings)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AppState.Loading)
}
