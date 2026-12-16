package com.verdia.app.ui.screens.light

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verdia.app.domain.model.LightNeed
import com.verdia.app.ui.components.LightGauge
import com.verdia.app.ui.components.Sparkline
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Funcionalidad avanzada: luxómetro con el sensor de luz ambiental del dispositivo.
 * Muestra la lectura en tiempo real, una gráfica de evolución y qué plantas encajan con esa luz.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightMeterScreen(
    onBack: () -> Unit,
    onPlantClick: (Long) -> Unit,
    viewModel: LightMeterViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Luxómetro") },
                navigationIcon = {
                    if (viewModel.hasTargetPlant) {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReadingCard(state)

            state.targetPlant?.let { plant ->
                val ok = state.targetMatches == true
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (ok) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        if (ok) "${plant.emoji} Esta ubicación es ideal para tu ${plant.name}."
                        else "${plant.emoji} Tu ${plant.name} necesita «${plant.light.label}» y aquí hay «${state.level.label}». Prueba otro sitio.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            if (!state.sensorAvailable) SimulationCard(state.lux, viewModel::onSimulatedLuxChange)

            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Evolución en tiempo real", style = MaterialTheme.typography.titleMedium)
                    Sparkline(state.history, Modifier.fillMaxWidth().height(90.dp))
                    Text(
                        "Últimas ${state.history.size} lecturas (escala logarítmica)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text("Plantas para «${state.level.label}»", style = MaterialTheme.typography.titleLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.suitablePlants, key = { it.id }) { plant ->
                    Card(
                        onClick = { onPlantClick(plant.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.width(130.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(plant.emoji, fontSize = 30.sp)
                            Text(plant.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
            LegendCard()
        }
    }
}

@Composable
private fun ReadingCard(state: LightMeterUiState) {
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LightGauge(state.lux, Modifier.fillMaxWidth(0.85f))
            Text(
                "${state.lux.roundToInt()} lux",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                state.level.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                if (state.sensorAvailable) "Apunta la parte frontal del móvil hacia la ventana"
                else "Este dispositivo no tiene sensor de luz: modo simulación",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SimulationCard(lux: Float, onChange: (Float) -> Unit) {
    Card(shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Simular luz", style = MaterialTheme.typography.titleMedium)
            // El slider trabaja en escala logarítmica (1 – 100.000 lux)
            Slider(
                value = log10(lux.coerceAtLeast(1f)),
                onValueChange = { onChange(10f.pow(it)) },
                valueRange = 0f..5f
            )
        }
    }
}

@Composable
private fun LegendCard() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Referencia", style = MaterialTheme.typography.titleMedium)
            LightNeed.entries.forEach { need ->
                Row {
                    Text(need.label, Modifier.weight(1f))
                    Text("${need.minLux} – ${need.maxLux} lux", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
