package com.verdia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verdia.app.data.preferences.ThemeMode
import com.verdia.app.ui.navigation.VerdiaNavHost
import com.verdia.app.ui.theme.VerdiaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appState by viewModel.appState.collectAsStateWithLifecycle()
            // La clase de tamaño de ventana se recalcula al rotar o redimensionar (diseño adaptativo)
            val windowSizeClass = calculateWindowSizeClass(this)

            when (val state = appState) {
                AppState.Loading -> VerdiaTheme {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    }
                }
                is AppState.Ready -> {
                    val dark = when (state.settings.themeMode) {
                        ThemeMode.SYSTEM -> null
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                    }
                    VerdiaTheme(darkTheme = dark, dynamicColor = state.settings.dynamicColor) {
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            VerdiaNavHost(
                                startLoggedIn = state.isLoggedIn,
                                isLoggedIn = state.isLoggedIn,
                                widthSizeClass = windowSizeClass.widthSizeClass
                            )
                        }
                    }
                }
            }
        }
    }
}
