package com.verdia.app.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdia.app.data.repository.AuthRepository
import com.verdia.app.data.repository.PlantRepository
import com.verdia.app.domain.model.GardenPlant
import com.verdia.app.domain.model.LightNeed
import com.verdia.app.domain.model.WateringLog
import com.verdia.app.ui.components.BarEntry
import com.verdia.app.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class StatsUiState(
    val isLoading: Boolean = true,
    val gardenCount: Int = 0,
    val totalWaterings: Int = 0,
    val weekWaterings: Int = 0,
    val weekBars: List<BarEntry> = emptyList(),
    val lightDistribution: List<BarEntry> = emptyList(),
    val thirsty: List<GardenPlant> = emptyList(),
    val streakDays: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    authRepository: AuthRepository,
    plantRepository: PlantRepository
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = authRepository.sessionUserId.flatMapLatest { userId ->
        if (userId == null) return@flatMapLatest flowOf(StatsUiState(isLoading = false))
        val today = LocalDate.now()
        val weekStart = today.minusDays(6)
        val since = weekStart.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        combine(
            plantRepository.garden(userId),
            plantRepository.wateringsSince(userId, since),
            plantRepository.wateringCount(userId)
        ) { garden, week, total ->
            StatsUiState(
                isLoading = false,
                gardenCount = garden.size,
                totalWaterings = total,
                weekWaterings = week.size,
                weekBars = buildWeekBars(week, weekStart),
                lightDistribution = LightNeed.entries.map { need ->
                    BarEntry(need.label, garden.count { it.plant.light == need })
                },
                thirsty = garden.filter { it.needsWater() },
                streakDays = streak(week, today)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    /** Agrupa los riegos de los últimos 7 días por día de la semana. */
    private fun buildWeekBars(logs: List<WateringLog>, weekStart: LocalDate): List<BarEntry> {
        val byDay = logs.groupingBy { DateUtils.toLocalDate(it.timestamp) }.eachCount()
        return (0L..6L).map { offset ->
            val day = weekStart.plusDays(offset)
            BarEntry(DateUtils.weekdayLetter(day), byDay[day] ?: 0)
        }
    }

    /** Días consecutivos (hasta hoy) en los que se ha regado al menos una planta. */
    private fun streak(logs: List<WateringLog>, today: LocalDate): Int {
        val days = logs.map { DateUtils.toLocalDate(it.timestamp) }.toSet()
        var count = 0
        var day = today
        while (day in days) {
            count++
            day = day.minusDays(1)
        }
        return count
    }
}
