package com.verdia.app.ui.screens.detail

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verdia.app.domain.model.Plant
import com.verdia.app.ui.components.DifficultyDots
import com.verdia.app.ui.components.EmptyState
import com.verdia.app.ui.components.InfoTile
import com.verdia.app.ui.components.PlantVisual
import com.verdia.app.ui.components.difficultyLabel
import com.verdia.app.util.DateUtils
import com.verdia.app.util.PhotoStorage
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    widthSizeClass: WindowWidthSizeClass,
    onBack: () -> Unit,
    onMeasureLight: (Long) -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    /* ---------------- Cámara: permiso en tiempo de ejecución + FileProvider ---------------- */
    // rememberSaveable para no perder la ruta si el sistema recrea la Activity mientras la cámara está abierta
    var pendingPhoto by rememberSaveable { mutableStateOf<String?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val path = pendingPhoto
        if (success && path != null) viewModel.onPhotoTaken(path) else PhotoStorage.delete(path)
        pendingPhoto = null
    }
    val launchCamera = {
        val file = PhotoStorage.createImageFile(context)
        pendingPhoto = file.absolutePath
        takePicture.launch(PhotoStorage.uriFor(context, file))
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera()
        else viewModel.showMessage("Sin permiso de cámara no podemos fotografiar tu planta")
    }
    val onCameraClick = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    /* ---------------- Notificaciones: permiso POST_NOTIFICATIONS (Android 13+) ---------------- */
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.scheduleDemoReminder()
        else viewModel.showMessage("Activa las notificaciones en Ajustes para recibir recordatorios")
    }
    val onReminderClick = {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else viewModel.scheduleDemoReminder()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(state.plant?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleGarden() }) {
                        Icon(
                            if (state.inGarden) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            if (state.inGarden) "Quitar de mi jardín" else "Añadir a mi jardín",
                            tint = if (state.inGarden) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        val plant = state.plant
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            plant == null -> EmptyState(
                "Planta no encontrada", "Puede que se haya eliminado del catálogo.",
                Modifier.padding(padding)
            )
            widthSizeClass == WindowWidthSizeClass.Compact -> {
                // Móvil: una sola columna con scroll
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Hero(plant, state.photoPath, onCameraClick, Modifier.fillMaxWidth().aspectRatio(1.3f))
                    DetailBody(state, plant, { viewModel.water() }, onReminderClick, { onMeasureLight(plant.id) })
                }
            }
            else -> {
                // Tablet / horizontal: dos paneles, imagen a la izquierda e información a la derecha
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Hero(plant, state.photoPath, onCameraClick, Modifier.weight(1f).fillMaxHeight())
                    Column(
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DetailBody(state, plant, { viewModel.water() }, onReminderClick, { onMeasureLight(plant.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun Hero(plant: Plant, photoPath: String?, onCameraClick: () -> Unit, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(28.dp))) {
        PlantVisual(plant.emoji, photoPath, Modifier.fillMaxSize(), emojiSize = 110)
        Button(
            onClick = onCameraClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
        ) {
            Icon(Icons.Filled.CameraAlt, null, Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(if (photoPath == null) "Hacer foto" else "Nueva foto")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailBody(
    state: DetailUiState,
    plant: Plant,
    onWater: () -> Unit,
    onReminder: () -> Unit,
    onMeasureLight: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(plant.name, style = MaterialTheme.typography.headlineMedium)
        Text(
            plant.scientificName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AssistChip(onClick = {}, label = { Text(plant.category) })
        AssistChip(onClick = {}, label = { Text(if (plant.petFriendly) "🐾 Apta para mascotas" else "⚠️ Tóxica para mascotas") })
    }
    Text(plant.description, style = MaterialTheme.typography.bodyLarge)

    // Fichas de cuidados en cuadrícula fluida (se reordenan según el ancho disponible)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        maxItemsInEachRow = 2
    ) {
        val tile = Modifier.weight(1f)
        InfoTile("Luz", plant.light.label, "☀️", tile)
        InfoTile("Riego", "Cada ${plant.wateringDays} días", "💧", tile)
        InfoTile("Temperatura", plant.temperature, "🌡️", tile)
        Card(
            modifier = tile,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("🌱")
                Text(difficultyLabel(plant.difficulty), style = MaterialTheme.typography.titleMedium)
                DifficultyDots(plant.difficulty)
            }
        }
    }

    WateringCard(state, onWater, onReminder)

    OutlinedButton(onClick = onMeasureLight, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.LightMode, null, Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text("Medir la luz de esta ubicación")
    }
}

@Composable
private fun WateringCard(state: DetailUiState, onWater: () -> Unit, onReminder: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (state.needsWater) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Riego", style = MaterialTheme.typography.titleLarge)
            val last = state.lastWatered
            val next = state.nextWatering
            Text(
                when {
                    !state.inGarden -> "Añádela a tu jardín para llevar el control de sus riegos."
                    last == null -> "Aún no has registrado ningún riego."
                    else -> "Último riego ${DateUtils.relative(last)}. " +
                        if (state.needsWater) "¡Le toca agua!" else "Próximo ${next?.let { DateUtils.relative(it) }}."
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onWater, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.WaterDrop, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("La he regado")
                }
                OutlinedButton(onClick = onReminder, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.NotificationsActive, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Avisar (10 s)")
                }
            }
            if (state.waterings.isNotEmpty()) {
                HorizontalDivider()
                Text("Historial", style = MaterialTheme.typography.titleSmall)
                // Lista corta dentro de una columna con scroll: Column normal (no Lazy anidado)
                state.waterings.take(5).forEach { log ->
                    Text("💧 ${DateUtils.formatDateTime(log.timestamp)}", style = MaterialTheme.typography.bodyMedium)
                }
                if (state.waterings.size > 5) {
                    Text(
                        "y ${state.waterings.size - 5} riegos más",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
