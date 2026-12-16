package com.verdia.app.ui.screens.light

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.verdia.app.data.repository.PlantRepository
import com.verdia.app.domain.model.LightNeed
import com.verdia.app.domain.model.Plant
import com.verdia.app.sensors.LightSensorRepository
import com.verdia.app.ui.navigation.LightMeterRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class LightMeterUiState(
    val sensorAvailable: Boolean = true,
    val lux: Float = 0f,
    val history: List<Float> = emptyList(),
    val level: LightNeed = LightNeed.LOW,
    val suitablePlants: List<Plant> = emptyList(),
    val targetPlant: Plant? = null
) {
    /** ¿La luz medida encaja con lo que necesita la planta recibida como parámetro? */
    val targetMatches: Boolean? get() = targetPlant?.let { it.light == level }
}

@HiltViewModel
class LightMeterViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    lightSensor: LightSensorRepository,
    plantRepository: PlantRepository
) : ViewModel() {

    private val plantId = savedStateHandle.toRoute<LightMeterRoute>().plantId
    val hasTargetPlant: Boolean = plantId != LightMeterRoute.NO_PLANT

    private val sensorAvailable = lightSensor.isAvailable

    /** Valor manual para dispositivos sin sensor de luz (modo simulación). */
    private val simulatedLux = MutableStateFlow(800f)

    private val luxSource: Flow<Float> = if (sensorAvailable) lightSensor.lux() else simulatedLux

    // Guardamos las últimas 40 lecturas para dibujar la gráfica en tiempo real
    private val readings = luxSource.scan(emptyList<Float>()) { acc, value -> (acc + value).takeLast(40) }

    private val targetPlant: Flow<Plant?> =
        if (hasTargetPlant) plantRepository.plant(plantId) else flowOf(null)

    val uiState: StateFlow<LightMeterUiState> = combine(
        readings,
        plantRepository.plants(),
        targetPlant
    ) { history, plants, target ->
        val lux = history.lastOrNull() ?: 0f
        val level = LightNeed.fromLux(lux)
        LightMeterUiState(
            sensorAvailable = sensorAvailable,
            lux = lux,
            history = history,
            level = level,
            suitablePlants = plants.filter { it.light == level },
            targetPlant = target
        )
    }.stateIn(
        // WhileSubscribed: el sensor se desregistra 5 s después de salir de la pantalla
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
        LightMeterUiState(sensorAvailable = sensorAvailable)
    )

    fun onSimulatedLuxChange(value: Float) { simulatedLux.value = value }
}
