package dev.brunodsf05.sweetagenda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import dev.brunodsf05.sweetagenda.data.repository.ThemePolarity
import dev.brunodsf05.sweetagenda.di.AppContainer
import dev.brunodsf05.sweetagenda.ui.composables.Background
import dev.brunodsf05.sweetagenda.ui.navigation.NavigationWrapper
import dev.brunodsf05.sweetagenda.ui.theme.SweetAgendaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val themeRepository = AppContainer.themeRepository
        var uiState: ThemePolarity? by mutableStateOf(null)

        lifecycleScope.launch {
            themeRepository.themePolarity.collect {
                uiState = it
            }
        }

        splashScreen.setKeepOnScreenCondition {
            uiState == null
        }

        setContent {
            val themePolarity = uiState ?: return@setContent
            val darkTheme = when (themePolarity) {
                ThemePolarity.AUTO -> isSystemInDarkTheme()
                ThemePolarity.LIGHT -> false
                ThemePolarity.DARK -> true
            }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ) { darkTheme }
                )
                onDispose {}
            }

            SweetAgendaTheme(darkTheme = darkTheme, dynamicColor = false) {
                Background(darkTheme) {
                    NavigationWrapper()
                }
            }
        }
    }
}