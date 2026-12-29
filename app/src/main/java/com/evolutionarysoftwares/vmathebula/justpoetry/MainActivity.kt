package com.evolutionarysoftwares.vmathebula.justpoetry

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Appearance
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.SettingsRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation.JustPoetryNavigation
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.JustPoetryTheme
import com.evolutionarysoftwares.vmathebula.justpoetry.widget.DailyPoemWidget
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(settings: SettingsRepository) : ViewModel() {
    /** Null until read from disk; the splash screen stays up so the theme never flips. */
    val appearance = settings.settings
        .map { it.appearance }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { viewModel.appearance.value == null }
        enableEdgeToEdge()
        setContent {
            val appearance by viewModel.appearance.collectAsStateWithLifecycle()
            val darkTheme = when (appearance) {
                Appearance.Light -> false
                Appearance.Dark -> true
                Appearance.System, null -> isSystemInDarkTheme()
            }
            DisposableEffect(darkTheme) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            JustPoetryTheme(darkTheme) { JustPoetryNavigation() }
        }
    }

    /** Otherwise the widget could show yesterday's poem beside the app showing today's. */
    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { DailyPoemWidget().updateAll(applicationContext) }
    }
}
