package com.verdia.app.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.verdia.app.data.repository.AuthRepository
import com.verdia.app.data.repository.PlantRepository
import com.verdia.app.data.repository.SettingsRepository
import com.verdia.app.domain.model.Plant
import com.verdia.app.domain.model.WateringLog
import com.verdia.app.notifications.ReminderScheduler
import com.verdia.app.ui.navigation.DetailRoute
import com.verdia.app.util.PhotoStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class DetailUiState(
    val isLoading: Boolean = true,
    val plant: Plant? = null,
    val inGarden: Boolean = false,
    val photoPath: String? = null,
    val waterings: List<WateringLog> = emptyList(),
    val remindersEnabled: Boolean = true
) {
    val lastWatered: Long? get() = waterings.firstOrNull()?.timestamp
    val nextWatering: Long?
        get() = plant?.let { p -> lastWatered?.plus(TimeUnit.DAYS.toMillis(p.wateringDays.toLong())) }
    val needsWater: Boolean
        get() = inGarden && (nextWatering?.let { it <= System.currentTimeMillis() } ?: true)
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val plantRepository: PlantRepository,
    private val authRepository: AuthRepository,
    settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    /** Parámetro recibido por navegación (DetailRoute.plantId). */
    val plantId: Long = savedStateHandle.toRoute<DetailRoute>().plantId

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private fun <T> perUser(default: T, block: (Long) -> Flow<T>): Flow<T> =
        authRepository.sessionUserId.flatMapLatest { id -> if (id == null) flowOf(default) else block(id) }

    val uiState: StateFlow<DetailUiState> = combine(
        plantRepository.plant(plantId),
        perUser<Boolean>(false) { plantRepository.isInGarden(it, plantId) },
        perUser<String?>(null) { plantRepository.gardenPhoto(it, plantId) },
        perUser<List<WateringLog>>(emptyList()) { plantRepository.waterings(it, plantId) },
        settingsRepository.settings.map { it.remindersEnabled }
    ) { plant, inGarden, photo, waterings, reminders ->
        DetailUiState(
            isLoading = false,
            plant = plant,
            inGarden = inGarden,
            photoPath = photo,
            waterings = waterings,
            remindersEnabled = reminders
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    private suspend fun userId(): Long = authRepository.sessionUserId.filterNotNull().first()

    fun toggleGarden() = viewModelScope.launch {
        val wasInGarden = uiState.value.inGarden
        plantRepository.toggleGarden(userId(), plantId)
        if (wasInGarden) reminderScheduler.cancel(plantId)
        _message.value = if (wasInGarden) "Eliminada de tu jardín" else "¡Añadida a tu jardín! 🌱"
    }

    fun water() = viewModelScope.launch {
        val state = uiState.value
        val plant = state.plant ?: return@launch
        val uid = userId()
        if (!state.inGarden) plantRepository.toggleGarden(uid, plantId)
        plantRepository.water(uid, plantId)
        _message.value = if (state.remindersEnabled) {
            reminderScheduler.schedule(plantId, plant.name, plant.wateringDays.toLong(), TimeUnit.DAYS)
            "Riego registrado 💧 Te avisaremos en ${plant.wateringDays} días"
        } else {
            "Riego registrado 💧"
        }
    }

    /** Recordatorio de demostración a los 10 segundos (para enseñar la notificación en la defensa). */
    fun scheduleDemoReminder() {
        val plant = uiState.value.plant ?: return
        reminderScheduler.schedule(plantId, plant.name, 10, TimeUnit.SECONDS)
        _message.value = "Recibirás un recordatorio en 10 segundos"
    }

    fun onPhotoTaken(path: String) = viewModelScope.launch {
        PhotoStorage.delete(uiState.value.photoPath) // borra la foto anterior
        plantRepository.setPhoto(userId(), plantId, path)
        _message.value = "Foto guardada 📸"
    }

    fun showMessage(text: String) { _message.value = text }

    fun messageShown() { _message.value = null }
}
