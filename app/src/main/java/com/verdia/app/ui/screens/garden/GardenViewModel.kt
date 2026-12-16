package com.verdia.app.ui.screens.garden

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdia.app.data.repository.AuthRepository
import com.verdia.app.data.repository.PlantRepository
import com.verdia.app.domain.model.GardenPlant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GardenUiState(
    val isLoading: Boolean = true,
    val plants: List<GardenPlant> = emptyList()
) {
    val thirstyCount: Int get() = plants.count { it.needsWater() }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GardenViewModel @Inject constructor(
    private val plantRepository: PlantRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<GardenUiState> = authRepository.sessionUserId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else plantRepository.garden(id) }
        .map { list -> GardenUiState(isLoading = false, plants = list.sortedByDescending { it.needsWater() }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GardenUiState())

    fun water(plantId: Long) = viewModelScope.launch {
        plantRepository.water(authRepository.sessionUserId.filterNotNull().first(), plantId)
    }
}
