package com.verdia.app.ui.screens.garden

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verdia.app.domain.model.GardenPlant
import com.verdia.app.ui.components.EmptyState
import com.verdia.app.ui.components.PlantVisual
import com.verdia.app.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GardenScreen(
    onPlantClick: (Long) -> Unit,
    onExplore: () -> Unit,
    viewModel: GardenViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Mi jardín") }) }) { padding ->
        when {
            state.isLoading -> Unit
            state.plants.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                EmptyState(
                    title = "Tu jardín está vacío",
                    message = "Pulsa el corazón de cualquier planta del catálogo para añadirla aquí.",
                    action = { Button(onClick = onExplore) { Text("Explorar el catálogo") } }
                )
            }
            else -> LazyVerticalGrid(
                // 1 columna en móvil vertical, 2 o más en horizontal / tablet
                columns = GridCells.Adaptive(minSize = 320.dp),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp,
                    top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        if (state.thirstyCount == 0) "Todas tus plantas están bien regadas ✨"
                        else "${state.thirstyCount} planta(s) necesitan agua hoy",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(state.plants, key = { it.plant.id }) { item ->
                    GardenItem(item, onClick = { onPlantClick(item.plant.id) }, onWater = { viewModel.water(item.plant.id) })
                }
            }
        }
    }
}

@Composable
private fun GardenItem(item: GardenPlant, onClick: () -> Unit, onWater: () -> Unit) {
    val thirsty = item.needsWater()
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (thirsty) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PlantVisual(
                emoji = item.plant.emoji,
                photoPath = item.photoPath,
                emojiSize = 34,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(item.plant.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    item.lastWatered?.let { "Regada ${DateUtils.relative(it)}" } ?: "Sin riegos registrados",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    if (thirsty) "💧 Le toca agua" else "Cada ${item.plant.wateringDays} días",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (thirsty) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledIconButton(
                onClick = onWater,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (thirsty) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Filled.WaterDrop, "Registrar riego")
            }
        }
    }
}
