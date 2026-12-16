package com.verdia.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdia.app.data.preferences.ThemeMode
import com.verdia.app.data.preferences.UserSettings
import com.verdia.app.data.repository.AuthRepository
import com.verdia.app.data.repository.PlantRepository
import com.verdia.app.data.repository.SettingsRepository
import com.verdia.app.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val settings: UserSettings = UserSettings(),
    val gardenCount: Int = 0,
    val wateringCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    plantRepository: PlantRepository
) : ViewModel() {

    private val gardenCount = authRepository.sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptySet()) else plantRepository.gardenIds(id)
    }
    private val wateringCount = authRepository.sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(0) else plantRepository.wateringCount(id)
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.currentUser,
        settingsRepository.settings,
        gardenCount,
        wateringCount
    ) { user, settings, garden, waterings ->
        ProfileUiState(user, settings, garden.size, waterings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    fun setReminders(enabled: Boolean) = viewModelScope.launch { settingsRepository.setRemindersEnabled(enabled) }

    fun updateName(name: String) = viewModelScope.launch {
        if (name.isNotBlank()) authRepository.updateName(authRepository.sessionUserId.filterNotNull().first(), name)
    }

    /** Al cerrar sesión, MainViewModel detecta el cambio y la navegación vuelve al login. */
    fun logout() = viewModelScope.launch { authRepository.logout() }

    fun deleteAccount() = viewModelScope.launch {
        authRepository.deleteAccount(authRepository.sessionUserId.filterNotNull().first())
    }
}
