package com.verdia.app.ui.screens.stats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verdia.app.ui.components.BarChart
import com.verdia.app.ui.components.DistributionBars
import com.verdia.app.ui.components.InfoTile

/** Funcionalidad avanzada: gráficos dibujados con Canvas a partir de los datos de Room. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(
    onPlantClick: (Long) -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Estadísticas") }) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Indicadores clave: en pantallas anchas se colocan en una sola fila
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val tile = Modifier.weight(1f).widthIn(min = 140.dp)
                InfoTile("Plantas en tu jardín", "${state.gardenCount}", "🌿", tile)
                InfoTile("Riegos esta semana", "${state.weekWaterings}", "💧", tile)
                InfoTile("Riegos totales", "${state.totalWaterings}", "📈", tile)
                InfoTile("Racha de días", "${state.streakDays}", "🔥", tile)
            }

            ChartCard("Riegos de los últimos 7 días") {
                BarChart(state.weekBars, Modifier.fillMaxWidth())
            }

            ChartCard("Tu jardín según la luz que necesita") {
                if (state.gardenCount == 0) Text("Añade plantas a tu jardín para ver este gráfico.")
                else DistributionBars(state.lightDistribution, Modifier.fillMaxWidth())
            }

            ChartCard("Necesitan agua ahora") {
                if (state.thirsty.isEmpty()) {
                    Text("Ninguna. ¡Buen trabajo! ✨")
                } else {
                    state.thirsty.forEach { item ->
                        ListItem(
                            headlineContent = { Text(item.plant.name) },
                            supportingContent = { Text("Cada ${item.plant.wateringDays} días") },
                            leadingContent = { Text(item.plant.emoji, fontSize = 26.sp) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            trailingContent = { Text("Ver ›", color = MaterialTheme.colorScheme.primary) },
                            // Toda la fila es pulsable para ir al detalle
                            modifier = Modifier.clickable { onPlantClick(item.plant.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
