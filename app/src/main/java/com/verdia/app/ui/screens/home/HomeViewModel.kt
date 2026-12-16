package com.verdia.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdia.app.data.repository.AuthRepository
import com.verdia.app.data.repository.PlantRepository
import com.verdia.app.domain.model.Plant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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

data class HomeUiState(
    val userName: String = "",
    val query: String = "",
    val selectedCategory: String? = null,
    val plants: List<Plant> = emptyList(),
    val beginnerPicks: List<Plant> = emptyList(),
    val gardenIds: Set<Long> = emptySet(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val plantRepository: PlantRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<String?>(null)

    private val gardenIds = authRepository.sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptySet()) else plantRepository.gardenIds(id)
    }

    /**
     * El estado de la pantalla se deriva combinando varios Flows reactivos:
     * cualquier cambio en Room, en la búsqueda o en el filtro recalcula la UI.
     */
    val uiState: StateFlow<HomeUiState> = combine(
        plantRepository.plants(),
        query,
        category,
        gardenIds,
        authRepository.currentUser
    ) { plants, q, cat, garden, user ->
        val filtered = plants.filter { p ->
            (cat == null || p.category == cat) &&
                (q.isBlank() || p.name.contains(q, ignoreCase = true) ||
                    p.scientificName.contains(q, ignoreCase = true))
        }
        HomeUiState(
            userName = user?.name?.substringBefore(" ").orEmpty(),
            query = q,
            selectedCategory = cat,
            plants = filtered,
            beginnerPicks = plants.filter { it.difficulty == 1 }.take(6),
            gardenIds = garden,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch { plantRepository.ensureSeeded() }
    }

    fun onQueryChange(value: String) { query.value = value }

    fun onCategorySelected(value: String?) {
        category.value = if (category.value == value) null else value
    }

    fun toggleGarden(plantId: Long) {
        viewModelScope.launch {
            val userId = authRepository.sessionUserId.filterNotNull().first()
            plantRepository.toggleGarden(userId, plantId)
        }
    }
}
